package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.Permissions;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class Disease implements SymptomHolder {

    private final DiseaseModelData data;
    private final List<InfectionCriteria> infectionCriteria;
    private final List<DiseaseSymptomData> symptoms;

    public Disease(@NotNull GameModelRegistry<Symptom> symptomsRegistry, @NotNull DiseaseModelData data) {
        this.data = data;
        this.infectionCriteria = this.data.infectionData().infectionCriterion().stream()
                .map(InfectionCriteriaData::createCriteria)
                .toList();
        this.symptoms = this.data.symptoms().stream()
                .flatMap(symptomData -> symptomsRegistry.getFor(symptomData.id())
                        .map(symptom -> new DiseaseSymptomData(symptom, symptomData)).stream())
                .toList();
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    public boolean canInfect(@NotNull OnlinePlayer subject) {
        return this.infectionCriteria.stream().anyMatch(criteria -> criteria.canInfect(subject));
    }

    public @NotNull List<InfectionCriteria> infectionCriteria() {
        return this.infectionCriteria;
    }

    public void tryTransmitInfection(
            @NotNull DisabledRegions disabledRegions,
            @NotNull Map<OnlinePlayer, Double> distanceMap
    ) {
        TransmissionData transmissionData = this.data.transmissionData();
        if (transmissionData == null) {
            return;
        }
        int radiusSquared = transmissionData.radius() * transmissionData.radius();
        for (Map.Entry<OnlinePlayer, Double> entry : distanceMap.entrySet()) {
            OnlinePlayer player = entry.getKey();
            if (disabledRegions.isDisabled(player.getPlayer().getLocation())
                    || player.getPlayer().hasPermission(Permissions.BYPASS_PERMISSION)
                    || player.isInfected(this)
            ) {
                return;
            }
            double distanceSquared = entry.getValue();
            if (distanceSquared <= radiusSquared
                    && Utils.shouldRollPercent(transmissionData.infectionRatePercent())) {
                player.addDisease(this);
            }
        }
    }

    /** Rolls which symptoms a newly infected player gets, records them and starts their effects. */
    public void applyTo(@NotNull OnlinePlayer onlinePlayer) {
        List<Symptom> rolled = this.symptoms.stream()
                .filter(symptom -> Utils.shouldRollPercent(symptom.symptomData().chancePercent()))
                .map(DiseaseSymptomData::symptom)
                .toList();
        onlinePlayer.getPlayerData().addDiseaseSymptoms(this.id(), rolled.stream().map(Symptom::id).toList());
        onlinePlayer.getPlayer().sendMessage(this.data.infectionMessage());
        rolled.forEach(symptom -> symptom.applyEffects(onlinePlayer, this, EffectSource.NEW));
    }

    public double getInfectionChance() {
        return this.data.infectionData().infectionChancePercent();
    }

    /** How often a player is checked against the infection criteria. */
    @NotNull
    public Duration getCheckInterval() {
        return this.data.infectionData().checkInterval();
    }

    public DiseaseModelData data() {
        return this.data;
    }

    @NotNull
    @Override
    public Component name() {
        return this.data.name();
    }

    public boolean isContagious() {
        return this.data.transmissionData() != null;
    }

    @NotNull
    public List<Symptom> symptoms() {
        return this.symptoms.stream().map(DiseaseSymptomData::symptom).toList();
    }

    @NotNull
    @Override
    public List<Symptom> activeSymptoms(@NotNull OnlinePlayer onlinePlayer) {
        return onlinePlayer.symptoms(onlinePlayer.getPlayerData().diseaseSymptoms(this.id()));
    }
}
