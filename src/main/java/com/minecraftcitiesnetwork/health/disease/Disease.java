package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Disease implements Identifiable, SymptomHolder {

    private static final SymptomProfileManager PROFILE_MANAGER =
            new SymptomProfileManager(Key.key("health:disease-profile"));

    private final DiseaseModelData data;
    private final List<InfectionCriteria> infectionCriteria;
    private final List<DiseaseSymptomData> symptoms;
    private final List<Symptom> flattenedSymptoms;
    private final TypedKey<SymptomProfile> profileKey;

    public Disease(@Nonnull GameModelRegistry<Symptom> symptomsRegistry, @Nonnull DiseaseModelData data) {
        this.data = data;
        this.infectionCriteria = this.data.infectionData().infectionCriterion().stream()
                .map(InfectionCriteriaData::createCriteria)
                .toList();
        this.symptoms = this.data.symptoms().stream()
                .map(symptomData -> {
                    Optional<Symptom> optionalSymptom = symptomsRegistry.getFor(symptomData.id());
                    return optionalSymptom.map(symptom -> new DiseaseSymptomData(symptom, symptomData)).orElse(null);
                })
                .filter(Objects::nonNull)
                .toList();
        this.flattenedSymptoms = this.symptoms.stream().map(DiseaseSymptomData::symptom).toList();
        this.profileKey = PROFILE_MANAGER.createKey(this);
    }


    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    public boolean canInfect(@Nonnull OnlinePlayer subject){
        for (InfectionCriteria criteria : this.infectionCriteria) {
            if (criteria.canInfect(subject)) {
                return true;
            }
        }
        return false;
    }

    public @Nonnull List<InfectionCriteria> infectionCriteria() {
        return this.infectionCriteria;
    }

    public void tryTransmitInfection(
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull Map<OnlinePlayer, Double> distanceMap
    ) {
        TransmissionData transmissionData = this.data.transmissionData();
        if (transmissionData == null) {
            return;
        }
        int radiusSquared = transmissionData.radius() * transmissionData.radius();
        for (Map.Entry<OnlinePlayer, Double> entry : distanceMap.entrySet()) {
            OnlinePlayer player = entry.getKey();
            if (diseaseManager.isDisabledRegion(player.getPlayer().getLocation())
                    || player.getPlayer().hasPermission("health.bypass")
                    || player.isInfected(this)
            ) {
                return;
            }
            double distanceSquared = entry.getValue();
            if (distanceSquared <= radiusSquared && rollTransmission()) {
                player.addDisease(this);
            }
        }
    }

    @Override
    public void applySymptoms(@Nonnull OnlinePlayer onlinePlayer, @Nonnull Collection<Symptom> symptoms) {
        onlinePlayer.getPlayerData().addDisease(this.id());
        PROFILE_MANAGER.applySymptoms(onlinePlayer, this.profileKey, symptoms);
    }

    public void applyTo(@Nonnull OnlinePlayer onlinePlayer) {
        List<Symptom> appliedSymptoms = new ArrayList<>();
        for (DiseaseSymptomData diseaseSymptomData : this.symptoms) {
            if (Utils.shouldRollPercent(diseaseSymptomData.symptomData().chancePercent())) {
                appliedSymptoms.add(diseaseSymptomData.symptom());
            }
        }
        applySymptoms(onlinePlayer, appliedSymptoms);
    }

    public void removeFrom(@Nonnull OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayerData().removeDisease(this.id());
        removeEffects(onlinePlayer);
        PROFILE_MANAGER.removeSymptoms(onlinePlayer, this.profileKey);
    }

    @Override
    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer, @Nonnull EffectSource source) {
        if (source.announces()) {
            Player player = onlinePlayer.getPlayer();
            player.sendMessage(this.data.infectionMessage());
        }
        List<Symptom> activeSymptoms = PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
        onlinePlayer.getPlayerData().addDiseaseSymptoms(this.id(), activeSymptoms.stream().map(Symptom::id).toList());
        activeSymptoms.forEach(symptom -> symptom.applyEffects(onlinePlayer, this, source));
    }

    @Override
    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayerData().clearDiseaseSymptoms(this.id());
        List<Symptom> activeSymptoms = PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
        activeSymptoms.forEach(symptom -> symptom.removeEffects(onlinePlayer));
    }

    @Override
    public void removeSymptom(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom) {
        onlinePlayer.getPlayerData().removeDiseaseSymptom(this.id(), symptom.id());
        PROFILE_MANAGER.removeSymptom(onlinePlayer, this.profileKey, symptom);
    }

    public double getTransmissionChance() {
        TransmissionData transmissionData = this.data.transmissionData();
        if (transmissionData == null) {
            return 0D;
        }
        return transmissionData.infectionRatePercent();
    }

    public int getTransmissionRadius() {
        TransmissionData transmissionData = this.data.transmissionData();
        if (transmissionData == null) {
            return 0;
        }
        return transmissionData.radius();
    }

    public boolean rollTransmission() {
        return Utils.shouldRollPercent(getTransmissionChance());
    }

    public double getInfectionChance() {
        return this.data.infectionData().infectionChancePercent();
    }

    /**
     * Per-disease cadence at which {@code OnlinePlayer} re-evaluates infection criteria and rolls
     * the {@code infection-chance-percent}. Defaults to {@link InfectionData#DEFAULT_CHECK_INTERVAL}
     * when not set in the disease config.
     */
    @Nonnull
    public Duration getCheckInterval() {
        return this.data.infectionData().checkInterval();
    }

    public String getId() {
        return this.data.id();
    }

    public DiseaseModelData data() {
        return this.data;
    }

    public Component displayName() {
        return this.data.name();
    }

    public Component description() {
        return this.data.description();
    }

    public boolean isContagious() {
        return this.data.transmissionData() != null;
    }

    @Nonnull
    public List<Symptom> symptoms() {
        return this.flattenedSymptoms;
    }

    @Nonnull
    @Override
    public List<Symptom> activeSymptoms(@Nonnull OnlinePlayer onlinePlayer) {
        return PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
    }
}

