package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import com.minecraftcitiesnetwork.health.bloodstream.Bloodstream;
import com.minecraftcitiesnetwork.health.configuration.DiseaseSettings;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.ConsoleCommands;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Server;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/** Everything that happens when one player gives a treatment to another, or to themselves. */
public class TreatmentService {

    private final DiseaseManager diseaseManager;
    private final PluginConfiguration pluginConfiguration;
    private final MessageContainer messageContainer;
    private final Server server;
    private final Logger logger;

    public TreatmentService(
            @NotNull DiseaseManager diseaseManager,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull MessageContainer messageContainer,
            @NotNull Server server,
            @NotNull Logger logger
    ) {
        this.diseaseManager = diseaseManager;
        this.pluginConfiguration = pluginConfiguration;
        this.messageContainer = messageContainer;
        this.server = server;
        this.logger = logger;
    }

    /** Cures what the treatment cures and starts its side effects, unless the dose is a lethal one. */
    public void administer(@NotNull Treatment treatment, @NotNull OnlinePlayer applicator,
                           @NotNull OnlinePlayer patient) {
        if (addDose(treatment, patient.getPlayerData())) {
            announce(treatment, applicator, patient,
                    "treatment.bonk.self", "treatment.bonk.victim", "treatment.bonk.applicator");
            patient.getPlayer().damage(overdoseDamage(patient.getPlayer()), overdoseSource(patient, applicator));
            return;
        }
        patient.addTreatment(treatment);
        boolean cured = cure(treatment, patient);
        applySideEffects(treatment, applicator, patient, !cured);
        tryApplyGeneralInfection(applicator, patient);
        if (cured) {
            Player treater = applicator.getPlayer();
            Player player = patient.getPlayer();
            this.server.getPluginManager().callEvent(new TreatmentCuredEvent(treater, player, treatment.id()));
            ConsoleCommands.run(treatment.data().curedCommands(),
                    Map.of("%player%", player.getName(), "%treater%", treater.getName()));
        }
        announce(treatment, applicator, patient,
                "treatment.administered-self", "treatment.received-other", "treatment.administered-other");
    }

    /** @return whether the treatment has now built up to a lethal amount */
    private boolean addDose(@NotNull Treatment treatment, @NotNull PlayerData patient) {
        if (treatment.data().treatmentReductionMultiplier() == null) {
            return false;
        }
        int level = Bloodstream.addDose(patient.bloodstreamLevel(treatment.id()),
                this.pluginConfiguration.root().disease().bloodstreamDoseUnits());
        patient.setBloodstreamLevel(treatment.id(), level);
        return Bloodstream.isBonk(level, treatment.data().bloodstreamBonkUnits());
    }

    /** @return false for a misdiagnosis: the patient had nothing this treats */
    private static boolean cure(@NotNull Treatment treatment, @NotNull OnlinePlayer patient) {
        List<Disease> cured = treatment.curedDiseases().stream().filter(patient::removeDisease).toList();
        cured.forEach(disease -> patient.getPlayer().sendMessage(disease.data().cureMessage()));
        return !cured.isEmpty();
    }

    private void applySideEffects(
            @NotNull Treatment treatment,
            @NotNull OnlinePlayer applicator,
            @NotNull OnlinePlayer patient,
            boolean misdiagnosis
    ) {
        TreatmentDamageAttribution.setApplicator(patient, treatment, applicator);
        for (SideEffectData sideEffect : treatment.data().sideEffects()) {
            boolean shouldApply = sideEffect.cause() == SideEffectCause.UNAVOIDABLE
                    || (misdiagnosis && sideEffect.cause() == SideEffectCause.MISDIAGNOSIS)
                    || Utils.shouldRollPercent(sideEffect.chancePercent());
            if (!shouldApply) {
                continue;
            }
            this.diseaseManager.symptomRegistry().getFor(sideEffect.symptomId()).ifPresentOrElse(
                    symptom -> treatment.startSideEffect(patient, symptom, sideEffect.duration()),
                    () -> this.logger.warning("Could not apply side effect symptom! Missing symptom with id: "
                            + sideEffect.symptomId()));
        }
    }

    private void tryApplyGeneralInfection(
            @NotNull OnlinePlayer applicator,
            @NotNull OnlinePlayer target
    ) {
        DiseaseSettings settings = this.pluginConfiguration.root().disease();
        String generalInfection = settings.generalInfectionDiseaseId();
        if (generalInfection == null || generalInfection.isBlank()) {
            return;
        }
        Optional<Disease> optionalDisease = this.diseaseManager.diseaseRegistry().getFor(generalInfection);
        if (optionalDisease.isEmpty()) {
            this.logger.warning(() -> "Failed to apply general infection! Missing disease with id: " + generalInfection);
            return;
        }
        boolean washed = applicator.keyValueStore().value(WashBasinController.WASH_BASIN_LAST_INTERACTION)
                .filter(washedAt -> !Instant.now().isAfter(washedAt.plus(settings.washBasinEffective())))
                .isPresent();
        if (washed) {
            target.addDisease(optionalDisease.get());
        }
    }

    /**
     * Tells whoever needs to know about {@code treatment}. When the patient applied it themselves
     * only {@code selfKey} is sent; otherwise the recipient gets {@code recipientKey} and the
     * applicator {@code applicatorKey}. Every key may use {@code <treatment>}, and the two
     * others-involved keys additionally get {@code <actor>} and {@code <target>} respectively.
     */
    private void announce(
            @NotNull Treatment treatment,
            @NotNull OnlinePlayer applicator,
            @NotNull OnlinePlayer patient,
            @NotNull String selfKey,
            @NotNull String recipientKey,
            @NotNull String applicatorKey
    ) {
        TagResolver treatmentName = Placeholder.component("treatment", treatment.name());
        Player player = patient.getPlayer();
        if (patient.equals(applicator)) {
            player.sendMessage(this.messageContainer.prefixedTemplate(selfKey, treatmentName));
            return;
        }
        player.sendMessage(this.messageContainer.prefixedTemplate(recipientKey, treatmentName,
                Placeholder.component("actor", applicator.getPlayer().name())));
        applicator.getPlayer().sendMessage(this.messageContainer.prefixedTemplate(applicatorKey, treatmentName,
                Placeholder.component("target", player.name())));
    }

    /**
     * {@link DamageType#GENERIC_KILL} bypasses armour, effects and invulnerability, so the overdose
     * does not need a damage value large enough to overwhelm them — armour durability loss scales
     * with the damage dealt, which is what previously destroyed the victim's gear.
     *
     * <p>When someone else administers the dose they are set as both the causing and the direct
     * entity: plugins that track combat listen for {@code EntityDamageByEntityEvent}, which the
     * server only raises for a source carrying a direct entity. Self-inflicted overdoses stay
     * unattributed — naming the victim as their own damager is what confused those plugins before.
     */
    @NotNull
    static DamageSource overdoseSource(@NotNull OnlinePlayer victim, @NotNull OnlinePlayer applicator) {
        DamageSource.Builder source = DamageSource.builder(DamageType.GENERIC_KILL);
        if (victim.equals(applicator)) {
            return source.build();
        }
        Player applicatorPlayer = applicator.getPlayer();
        return source.withCausingEntity(applicatorPlayer).withDirectEntity(applicatorPlayer).build();
    }

    /** Exactly enough to kill through {@link #overdoseSource}, and never a no-op zero. */
    static double overdoseDamage(@NotNull Player victim) {
        return Math.max(victim.getHealth() + victim.getAbsorptionAmount(), 1.0D);
    }
}
