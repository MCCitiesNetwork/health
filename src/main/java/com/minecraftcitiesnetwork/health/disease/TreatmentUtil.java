package com.minecraftcitiesnetwork.health.disease;

import io.papermc.paper.util.Tick;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.configuration.DiseaseSettings;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

public class TreatmentUtil {

    private final GameModelRegistry<Symptom> symptomRegistry;
    private final GameModelRegistry<Disease> diseaseRegistry;
    private final PluginConfiguration pluginConfiguration;
    private final Server server;

    private final Logger logger;
    @Nullable
    private String generalInfection;
    private Duration washBasinEffective;

    public TreatmentUtil(
            @NotNull GameModelRegistry<Symptom> symptomRegistry,
            @NotNull GameModelRegistry<Disease> diseaseRegistry,
            @NotNull Logger logger,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull Server server
    ) {
        this.symptomRegistry = symptomRegistry;
        this.diseaseRegistry = diseaseRegistry;
        this.logger = logger;
        this.pluginConfiguration = pluginConfiguration;
        this.server = server;
        reloadFromConfiguration();
    }

    /** Reload disease-related options from {@code disease.*} in {@link PluginConfiguration}. */
    public void reloadFromConfiguration() {
        DiseaseSettings disease = this.pluginConfiguration.root().disease();
        String raw = disease.generalInfectionDiseaseId();
        this.generalInfection = (raw == null || raw.isBlank()) ? null : raw;
        this.washBasinEffective = disease.washBasinEffective();
    }

    public void applyTreatment(@NotNull OnlinePlayer applicator,
                               @NotNull OnlinePlayer target,
                               @NotNull Treatment treatment) {
        boolean misdiagnosis = applyTreatment(target, treatment);

        applySideEffects(target, treatment, misdiagnosis, applicator);
        tryApplyGeneralInfection(applicator, target);
        if (misdiagnosis) {
            return;
        }
        this.server.getPluginManager().callEvent(new TreatmentCuredEvent(
                applicator.getPlayer(), target.getPlayer(), treatment.id()));
        Map<String, String> placeholders = Map.of(
                "%player%", target.getPlayer().getName(),
                "%treater%", applicator.getPlayer().getName());
        treatment.curedCommands()
                .forEach(command -> this.server.dispatchCommand(this.server.getConsoleSender(),
                        CommandUtil.doReplacements(command, placeholders)));
    }

    public boolean applyTreatment(@NotNull OnlinePlayer target, @NotNull Treatment treatment) {
        Player player = target.getPlayer();
        var curedDiseases = treatment.curedDiseases().stream().filter(target::removeDisease).toList();
        curedDiseases.stream()
                .map(disease -> disease.data().cureMessage())
                .forEach(player::sendMessage);
        return curedDiseases.isEmpty();
    }

    public void applySideEffects(
            @NotNull OnlinePlayer target,
            @NotNull Treatment treatment,
            boolean misdiagnosis,
            @NotNull OnlinePlayer applicator
    ) {
        TreatmentDamageAttribution.setApplicator(target, treatment, applicator);
        Collection<SideEffectData> sideEffects = treatment.sideEffects();
        Collection<Symptom> toApply = new ArrayList<>();
        for (SideEffectData sideEffectData : sideEffects) {
            boolean shouldApply;
            if (sideEffectData.cause() == SideEffectCause.UNAVOIDABLE
            || (misdiagnosis && sideEffectData.cause() == SideEffectCause.MISDIAGNOSIS)) {
                shouldApply = true;
            } else {
                shouldApply = Utils.shouldRollPercent(sideEffectData.chancePercent());
            }
            if (!shouldApply) {
                continue;
            }
            String symptomId = sideEffectData.symptomId();
            Optional<Symptom> optionalSymptom = this.symptomRegistry.getFor(symptomId);
            if (optionalSymptom.isEmpty()) {
                this.logger.warning(() -> "Could not apply side effect symptom! Missing symptom with id: " + symptomId);
                continue;
            }
            Symptom symptom = optionalSymptom.get();
            toApply.add(symptom);
            scheduleSideEffectRemoval(target, treatment, symptomId, sideEffectData.duration());
        }
        treatment.applySymptoms(target, toApply);
        treatment.applyEffects(target, EffectSource.NEW);
    }

    public void scheduleSideEffectRemoval(
            @NotNull OnlinePlayer target,
            @NotNull Treatment treatment,
            @NotNull String symptomId,
            @NotNull Duration duration
    ) {
        int durationTicks = Tick.tick().fromDuration(duration);
        if (durationTicks <= 0) {
            this.symptomRegistry.getFor(symptomId)
                    .ifPresent(symptom -> treatment.removeSymptom(target, symptom));
            return;
        }
        target.getTaskContainer(treatment)
                .scheduleTask(() -> this.symptomRegistry.getFor(symptomId)
                        .ifPresent(symptom -> treatment.removeSymptom(target, symptom)), durationTicks);
    }

    public void scheduleRemovalForRestoredSideEffects(
            @NotNull OnlinePlayer target,
            @NotNull Treatment treatment,
            @NotNull Collection<Symptom> restoredSymptoms
    ) {
        for (Symptom symptom : restoredSymptoms) {
            String symptomId = symptom.id();
            Optional<SideEffectData> sideEffect = treatment.sideEffects().stream()
                    .filter(data -> data.symptomId().equals(symptomId))
                    .findFirst();
            if (sideEffect.isEmpty()) {
                this.logger.warning(() ->
                        "Could not schedule side effect removal for restored symptom '" + symptomId
                                + "' on treatment '" + treatment.id() + "': no matching side-effect config");
                continue;
            }
            scheduleSideEffectRemoval(target, treatment, symptomId, sideEffect.get().duration());
        }
    }

    private void tryApplyGeneralInfection(
            @NotNull OnlinePlayer applicator,
            @NotNull OnlinePlayer target
    ) {
        if (this.generalInfection == null) {
            return;
        }
        Optional<Disease> optionalDisease = this.diseaseRegistry.getFor(this.generalInfection);
        if (optionalDisease.isEmpty()) {
            this.logger.warning(() -> "Failed to apply general infection! Missing disease with id: " + this.generalInfection);
            return;
        }
        Disease disease = optionalDisease.get();
        KeyValueStore valueStore = applicator.keyValueStore();
        Optional<Instant> optionalWashBasinInteraction = valueStore.value(WashBasinController.WASH_BASIN_LAST_INTERACTION);
        if (optionalWashBasinInteraction.isEmpty()) {
            return;
        }
        Instant instant = optionalWashBasinInteraction.get();
        if (Instant.now().isAfter(instant.plus(this.washBasinEffective))) {
            return;
        }
        target.addDisease(disease);
    }

}
