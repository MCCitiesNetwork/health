package com.minecraftcitiesnetwork.health.surgery;

import io.papermc.paper.util.Tick;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.disease.SurgeryTreatment;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentUtil;
import com.minecraftcitiesnetwork.health.disease.model.DamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.LethalDamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.MovementInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionConsequence;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryProcedure;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryStep;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/**
 * Orchestrates the lifecycle of an active surgery: validation, step advancement, deadline
 * scheduling, interruption handling, and final hand-off to {@link TreatmentUtil}. Sessions live
 * in {@link SurgerySessionManager}; persistent lockouts live in
 * {@link OnlinePlayer#keyValueStore()} under {@link #SURGERY_LOCKOUT}.
 */
public class SurgeryService {

    public static final TypedKey<Instant> SURGERY_LOCKOUT =
            new TypedKey<>(Instant.class, Key.key("health:surgery-lockout"));

    private final Plugin plugin;
    private final PlayerManager playerManager;
    private final SurgerySessionManager sessionManager;
    private final TreatmentUtil treatmentUtil;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final MessageContainer messageContainer;
    private final Logger logger;

    public SurgeryService(
            @Nonnull Plugin plugin,
            @Nonnull PlayerManager playerManager,
            @Nonnull SurgerySessionManager sessionManager,
            @Nonnull TreatmentUtil treatmentUtil,
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull MessageContainer messageContainer,
            @Nonnull Logger logger
    ) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.sessionManager = sessionManager;
        this.treatmentUtil = treatmentUtil;
        this.treatmentRegistry = treatmentRegistry;
        this.messageContainer = messageContainer;
        this.logger = logger;
    }

    @Nonnull
    public SurgerySessionManager sessionManager() {
        return this.sessionManager;
    }

    /** Find the surgery (if any) whose first step's nexo-id matches the given id. */
    @Nonnull
    public Optional<SurgeryTreatment> findSurgeryStartingWith(@Nonnull String nexoId) {
        return this.treatmentRegistry.values().stream()
                .filter(SurgeryTreatment.class::isInstance)
                .map(SurgeryTreatment.class::cast)
                .filter(surgery -> {
                    var steps = surgery.procedure().steps();
                    return !steps.isEmpty() && steps.get(0).nexoId().equals(nexoId);
                })
                .findFirst();
    }

    @Nullable
    public SurgeryTreatment surgeryById(@Nonnull String id) {
        return this.treatmentRegistry.getFor(id)
                .filter(SurgeryTreatment.class::isInstance)
                .map(SurgeryTreatment.class::cast)
                .orElse(null);
    }

    /**
     * Try to start a new surgery. Validates self-target, lockouts, busy parties, distance, and
     * basin proximity (if required). On success, the first step is treated as completed
     * (its on-success-side-effects fire) and the session advances to step 1.
     *
     * @return {@code true} when a session was created (caller should consume the held item).
     */
    public boolean tryStart(@Nonnull OnlinePlayer applicator,
                            @Nonnull OnlinePlayer target,
                            @Nonnull SurgeryTreatment surgery) {
        Player surgeon = applicator.getPlayer();
        Player patient = target.getPlayer();
        if (surgeon.getUniqueId().equals(patient.getUniqueId())) {
            sendPrefixed(surgeon, "surgery.self-denied");
            return false;
        }
        if (this.sessionManager.bySurgeon(surgeon.getUniqueId()) != null) {
            sendPrefixed(surgeon, "surgery.busy-surgeon");
            return false;
        }
        if (this.sessionManager.byPatient(patient.getUniqueId()) != null) {
            sendPrefixed(surgeon, "surgery.busy-patient");
            return false;
        }
        Optional<Instant> lockout = target.keyValueStore().value(SURGERY_LOCKOUT);
        if (lockout.isPresent() && Instant.now().isBefore(lockout.get())) {
            sendPrefixed(surgeon, "surgery.lockout");
            return false;
        }
        SurgeryProcedure procedure = surgery.procedure();
        if (procedure.steps().isEmpty()) {
            this.logger.warning(() -> "Surgery '" + surgery.id() + "' has no steps; ignoring.");
            return false;
        }
        if (!surgeon.getWorld().equals(patient.getWorld())
                || surgeon.getLocation().distance(patient.getLocation()) > procedure.maxDistanceBlocks()) {
            sendPrefixed(surgeon, "surgery.too-far");
            return false;
        }
        boolean staleBasin = false;
        if (procedure.requiresBasinProximity()) {
            Optional<Instant> lastBasin = applicator.keyValueStore().value(WashBasinController.WASH_BASIN_LAST_INTERACTION);
            if (lastBasin.isEmpty()) {
                sendPrefixed(surgeon, "surgery.basin-required");
                return false;
            }
            Duration staleThreshold = procedure.staleBasinThreshold();
            if (staleThreshold != null && Instant.now().isAfter(lastBasin.get().plus(staleThreshold))) {
                staleBasin = true;
            }
        }
        Instant now = Instant.now();
        SurgerySession session = new SurgerySession(
                surgery.id(),
                surgeon.getUniqueId(),
                patient.getUniqueId(),
                now,
                now.plus(procedure.maxProcedureWindow()),
                staleBasin
        );
        if (!this.sessionManager.start(session)) {
            sendPrefixed(surgeon, "surgery.busy-patient");
            return false;
        }
        // First step is being completed by this initial right-click.
        SurgeryStep firstStep = procedure.steps().get(0);
        this.treatmentUtil.applySideEffects(target, surgery, firstStep.onSuccessSideEffects(), false);
        sendPrefixed(surgeon, "surgery.started",
                Placeholder.component("surgery", surgery.displayName()),
                Placeholder.unparsed("target", patient.getName()));
        sendPrefixed(patient, "surgery.received",
                Placeholder.component("surgery", surgery.displayName()),
                Placeholder.unparsed("surgeon", surgeon.getName()));
        if (staleBasin) {
            sendPrefixed(surgeon, "surgery.basin-stale");
        }
        advanceStep(surgery, session);
        return true;
    }

    /**
     * Process a right-click on the patient while a session is active. Returns {@code true} when
     * the interaction was consumed by the surgery flow (so the listener should consume the item
     * and cancel the event).
     */
    public boolean handleStep(@Nonnull OnlinePlayer applicator,
                              @Nonnull OnlinePlayer target,
                              @Nonnull SurgerySession session,
                              @Nonnull String nexoId) {
        Player surgeon = applicator.getPlayer();
        if (!session.surgeonUuid().equals(surgeon.getUniqueId())) {
            sendPrefixed(surgeon, "surgery.busy-surgeon");
            return true;
        }
        if (!session.patientUuid().equals(target.getPlayer().getUniqueId())) {
            sendPrefixed(surgeon, "surgery.wrong-patient");
            return true;
        }
        SurgeryTreatment surgery = surgeryById(session.procedureId());
        if (surgery == null) {
            this.sessionManager.end(session.patientUuid());
            return false;
        }
        SurgeryStep currentStep = surgery.procedure().steps().get(session.currentStepIndex());
        if (!currentStep.nexoId().equals(nexoId)) {
            this.treatmentUtil.applySideEffects(target, surgery, currentStep.onFailureSideEffects(), false);
            sendPrefixed(surgeon, "surgery.wrong-item");
            return true;
        }
        this.treatmentUtil.applySideEffects(target, surgery, currentStep.onSuccessSideEffects(), false);
        sendPrefixed(surgeon, "surgery.step-success",
                Placeholder.unparsed("step", String.valueOf(session.currentStepIndex() + 1)));
        advanceStep(surgery, session);
        return true;
    }

    private void advanceStep(@Nonnull SurgeryTreatment surgery, @Nonnull SurgerySession session) {
        int next = session.currentStepIndex() + 1;
        session.currentStepIndex(next);
        cancelStepDeadline(session);
        if (next >= surgery.procedure().steps().size()) {
            finish(surgery, session);
            return;
        }
        SurgeryStep upcoming = surgery.procedure().steps().get(next);
        Instant deadline = Instant.now().plus(upcoming.windowDuration());
        session.stepDeadline(deadline);
        long ticks = Tick.tick().fromDuration(upcoming.windowDuration());
        BukkitTask task = Bukkit.getScheduler().runTaskLater(this.plugin,
                () -> handleStepTimeout(session.patientUuid()), ticks);
        session.stepDeadlineTask(task);
        ensureProcedureDeadline(surgery, session);
        // Notify both sides of the new step instruction.
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        OnlinePlayer patient = onlineOrNull(session.patientUuid());
        Component instruction = upcoming.instruction();
        if (surgeon != null) {
            sendPrefixed(surgeon.getPlayer(), "surgery.step-prompt",
                    Placeholder.unparsed("step", String.valueOf(next + 1)),
                    Placeholder.component("instruction", instruction));
        }
        if (patient != null) {
            sendPrefixed(patient.getPlayer(), "surgery.step-prompt",
                    Placeholder.unparsed("step", String.valueOf(next + 1)),
                    Placeholder.component("instruction", instruction));
        }
    }

    private void ensureProcedureDeadline(@Nonnull SurgeryTreatment surgery, @Nonnull SurgerySession session) {
        if (session.procedureDeadlineTask() != null && !session.procedureDeadlineTask().isCancelled()) {
            return;
        }
        long remainingTicks = Tick.tick().fromDuration(
                Duration.between(Instant.now(), session.procedureDeadline()));
        if (remainingTicks <= 0L) {
            handleProcedureTimeout(session.patientUuid());
            return;
        }
        BukkitTask task = Bukkit.getScheduler().runTaskLater(this.plugin,
                () -> handleProcedureTimeout(session.patientUuid()), remainingTicks);
        session.procedureDeadlineTask(task);
    }

    private void cancelStepDeadline(@Nonnull SurgerySession session) {
        BukkitTask task = session.stepDeadlineTask();
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
        session.stepDeadlineTask(null);
        session.stepDeadline(null);
    }

    private void handleStepTimeout(@Nonnull java.util.UUID patientUuid) {
        SurgerySession session = this.sessionManager.byPatient(patientUuid);
        if (session == null) {
            return;
        }
        SurgeryTreatment surgery = surgeryById(session.procedureId());
        if (surgery == null) {
            this.sessionManager.end(patientUuid);
            return;
        }
        SurgeryStep currentStep = surgery.procedure().steps().get(session.currentStepIndex());
        OnlinePlayer patient = onlineOrNull(session.patientUuid());
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        if (patient != null) {
            this.treatmentUtil.applySideEffects(patient, surgery, currentStep.onFailureSideEffects(), false);
        }
        if (surgeon != null) {
            sendPrefixed(surgeon.getPlayer(), "surgery.step-timeout");
        }
        if (patient != null) {
            sendPrefixed(patient.getPlayer(), "surgery.step-timeout");
        }
        // Treat as major interruption (lose progress) when step timer expires.
        abortFromTimeout(session, SurgerySeverity.MAJOR);
    }

    private void handleProcedureTimeout(@Nonnull java.util.UUID patientUuid) {
        SurgerySession session = this.sessionManager.byPatient(patientUuid);
        if (session == null) {
            return;
        }
        abortFromTimeout(session, SurgerySeverity.MAJOR);
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        if (surgeon != null) {
            sendPrefixed(surgeon.getPlayer(), "surgery.procedure-timeout");
        }
    }

    /**
     * Apply a configured interruption rule to the session. Side effects from the rule's
     * consequence are applied to the patient via {@link TreatmentUtil#applySideEffects};
     * a non-aborting consequence degrades the session's success-chance multiplier and
     * preserves progress; an aborting consequence ends the session; a {@code CRITICAL}
     * aborting consequence additionally writes a lockout instant to the patient's
     * persistent {@code keyValueStore}.
     */
    public void applyInterruption(@Nonnull SurgerySession session, @Nonnull SurgeryInterruptionRule rule) {
        SurgeryTreatment surgery = surgeryById(session.procedureId());
        if (surgery == null) {
            this.sessionManager.end(session.patientUuid());
            return;
        }
        SurgeryInterruptionConsequence consequence = rule.consequence();
        OnlinePlayer patient = onlineOrNull(session.patientUuid());
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        if (patient != null && !consequence.sideEffects().isEmpty()) {
            this.treatmentUtil.applySideEffects(patient, surgery, consequence.sideEffects(), false);
        }
        if (!consequence.abort()) {
            session.multiplySuccessChance(consequence.successChanceMultiplier());
            notifyInterruption(surgeon, patient, consequence.severity());
            return;
        }
        if (consequence.severity() == SurgerySeverity.CRITICAL) {
            Duration lockoutDuration = consequence.lockoutDuration();
            if (lockoutDuration != null && !lockoutDuration.isZero() && patient != null) {
                patient.keyValueStore().value(SURGERY_LOCKOUT, Instant.now().plus(lockoutDuration));
            }
        }
        this.sessionManager.end(session.patientUuid());
        notifyInterruption(surgeon, patient, consequence.severity());
    }

    /**
     * End the session with the given severity but no configured consequence — used for internal
     * timeout-driven aborts where no rule was matched. Does not apply side effects, lockout,
     * or multiplier changes.
     */
    private void abortFromTimeout(@Nonnull SurgerySession session, @Nonnull SurgerySeverity severity) {
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        OnlinePlayer patient = onlineOrNull(session.patientUuid());
        this.sessionManager.end(session.patientUuid());
        notifyInterruption(surgeon, patient, severity);
    }

    /** Cancel a session without applying any interruption side effects (e.g. on player quit). */
    public void cancelQuietly(@Nonnull SurgerySession session) {
        this.sessionManager.end(session.patientUuid());
    }

    /**
     * Find the highest-severity {@link MovementInterruptionRule} whose {@code distanceThreshold}
     * is met by the current surgeon-patient distance. Returns {@code null} when no rule matches.
     */
    @Nonnull
    public Optional<SurgeryInterruptionRule> classifyMovement(@Nonnull SurgeryTreatment surgery, double distanceBlocks) {
        return surgery.procedure().interruptionRules().stream()
                .filter(MovementInterruptionRule.class::isInstance)
                .map(MovementInterruptionRule.class::cast)
                .filter(rule -> distanceBlocks >= rule.distanceThreshold())
                .max(Comparator.comparing(rule -> rule.consequence().severity()))
                .map(SurgeryInterruptionRule.class::cast);
    }

    /**
     * Find the highest-severity damage rule that matches the event. A
     * {@link DamageInterruptionRule} matches when {@code damageHearts >= hpThreshold}; a
     * {@link LethalDamageInterruptionRule} matches when {@code lethalHit} is {@code true}.
     */
    @Nullable
    public SurgeryInterruptionRule classifyDamage(@Nonnull SurgeryTreatment surgery, double damageHearts, boolean lethalHit) {
        return surgery.procedure().interruptionRules().stream()
                .filter(rule -> matchesDamage(rule, damageHearts, lethalHit))
                .max(Comparator.comparing(rule -> rule.consequence().severity()))
                .orElse(null);
    }

    private static boolean matchesDamage(@Nonnull SurgeryInterruptionRule rule, double damageHearts, boolean lethalHit) {
        if (rule instanceof DamageInterruptionRule damageRule) {
            return damageHearts >= damageRule.hpThreshold();
        }
        if (rule instanceof LethalDamageInterruptionRule) {
            return lethalHit;
        }
        return false;
    }

    private void finish(@Nonnull SurgeryTreatment surgery, @Nonnull SurgerySession session) {
        this.sessionManager.end(session.patientUuid());
        OnlinePlayer surgeon = onlineOrNull(session.surgeonUuid());
        OnlinePlayer patient = onlineOrNull(session.patientUuid());
        if (patient == null || surgeon == null) {
            return;
        }
        boolean forceMisdiagnosis = session.successChanceMultiplier() < 1.0D
                && ThreadLocalRandom.current().nextDouble() > session.successChanceMultiplier();
        if (forceMisdiagnosis) {
            // Apply only the unavoidable + misdiagnosis-bound side effects; skip the cure and commands.
            this.treatmentUtil.applySideEffects(patient, surgery, true);
            sendPrefixed(surgeon.getPlayer(), "surgery.completed-failed",
                    Placeholder.component("surgery", surgery.displayName()),
                    Placeholder.unparsed("target", patient.getPlayer().getName()));
            sendPrefixed(patient.getPlayer(), "surgery.completed-failed",
                    Placeholder.component("surgery", surgery.displayName()),
                    Placeholder.unparsed("surgeon", surgeon.getPlayer().getName()));
            return;
        }
        patient.applyTreatment(surgery, surgeon);
        sendPrefixed(surgeon.getPlayer(), "surgery.completed",
                Placeholder.component("surgery", surgery.displayName()),
                Placeholder.unparsed("target", patient.getPlayer().getName()));
        sendPrefixed(patient.getPlayer(), "surgery.completed",
                Placeholder.component("surgery", surgery.displayName()),
                Placeholder.unparsed("surgeon", surgeon.getPlayer().getName()));
    }

    private void notifyInterruption(@Nullable OnlinePlayer surgeon,
                                    @Nullable OnlinePlayer patient,
                                    @Nonnull SurgerySeverity severity) {
        String key = switch (severity) {
            case MINOR -> "surgery.interrupted.minor";
            case MAJOR -> "surgery.interrupted.major";
            case CRITICAL -> "surgery.interrupted.critical";
        };
        if (surgeon != null) {
            sendPrefixed(surgeon.getPlayer(), key);
        }
        if (patient != null) {
            sendPrefixed(patient.getPlayer(), key);
        }
    }

    @Nullable
    private OnlinePlayer onlineOrNull(@Nonnull java.util.UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return null;
        }
        return this.playerManager.getOnlinePlayer(player);
    }

    private void sendPrefixed(@Nonnull org.bukkit.command.CommandSender sender,
                              @Nonnull String key,
                              @Nonnull net.kyori.adventure.text.minimessage.tag.resolver.TagResolver... resolvers) {
        if (resolvers.length == 0) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor(key));
        } else {
            sender.sendMessage(this.messageContainer.prefixedTemplate(key, resolvers));
        }
    }
}
