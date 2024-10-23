/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.disease;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.disease.model.TransmissionData;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;
import tr.zeltuv.democracy.utils.store.KeyValueStore;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Disease implements Identifiable {

    private static final TypedKey<KeyValueStore> KEY_DISEASE_PROFILE_STORE =
            new TypedKey<>(KeyValueStore.class, Key.key("democracyhealth:disease-profile"));

    private final DiseaseModelData data;
    private final List<InfectionCriteria> infectionCriteria;
    private final List<DiseaseSymptomData> symptoms;
    private final List<Symptom> flattenedSymptoms;
    private final TypedKey<DiseaseProfile> profileKey;

    public Disease(@Nonnull GameModelRegistry<Symptom> symptomsRegistry, @Nonnull DiseaseModelData data) {
        this.data = data;
        this.profileKey = new TypedKey<>(DiseaseProfile.class, Key.key(data.id()));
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

    public void tryTransmissionInfection(@Nonnull DiseaseManager diseaseManager, @Nonnull OnlinePlayer player) {
        if (diseaseManager.isDisabledRegion(player.getPlayer().getLocation())
                || player.getPlayer().hasPermission("democracyhealth.bypass")
                || player.isInfected(this)
        ) {
            return;
        }

        if (rollTransmission()) {
            player.addDisease(this);
        }
    }

    public void applySymptoms(@Nonnull OnlinePlayer onlinePlayer, @Nonnull Collection<Symptom> symptoms) {
        KeyValueStore valueStore = onlinePlayer.keyValueStore()
                .getOrCreate(KEY_DISEASE_PROFILE_STORE, KeyValueStore::new);
        DiseaseProfile diseaseProfile = new DiseaseProfile(symptoms);
        valueStore.value(this.profileKey, diseaseProfile);
        onlinePlayer.getPlayerData().addDisease(this.id());
        applyEffects(onlinePlayer);
    }

    public void applyTo(@Nonnull OnlinePlayer onlinePlayer) {
        KeyValueStore valueStore = onlinePlayer.keyValueStore()
                .getOrCreate(KEY_DISEASE_PROFILE_STORE, KeyValueStore::new);
        List<Symptom> appliedSymptoms = new ArrayList<>();
        for (DiseaseSymptomData diseaseSymptomData : this.symptoms) {
            if (Utils.shouldRollPercent(diseaseSymptomData.symptomData().chancePercent())) {
                appliedSymptoms.add(diseaseSymptomData.symptom());
            }
        }
        DiseaseProfile diseaseProfile = new DiseaseProfile(appliedSymptoms);
        valueStore.value(this.profileKey, diseaseProfile);
        onlinePlayer.getPlayerData().addDisease(this.id());
        applyEffects(onlinePlayer);
    }

    public void removeFrom(@Nonnull OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayerData().removeDisease(this.id());
        removeEffects(onlinePlayer);
        onlinePlayer.keyValueStore().value(KEY_DISEASE_PROFILE_STORE).ifPresent(store -> store.remove(this.profileKey));
    }

    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        player.sendMessage(this.data.infectionMessage());
        Optional<DiseaseProfile> optionalProfile = onlinePlayer.keyValueStore().value(KEY_DISEASE_PROFILE_STORE)
                .flatMap(store -> store.value(this.profileKey));
        if (optionalProfile.isEmpty()) {
            return;
        }
        DiseaseProfile profile = optionalProfile.get();
        onlinePlayer.getPlayerData().addSymptoms(this.id(), profile.symptoms().stream().map(Symptom::id).toList());
        profile.symptoms().forEach(symptom -> symptom.applyEffects(onlinePlayer));
    }

    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayerData().clearSymptoms(this.id());
        Optional<DiseaseProfile> optional = onlinePlayer.keyValueStore().value(KEY_DISEASE_PROFILE_STORE)
                .flatMap(store -> store.value(this.profileKey));
        if (optional.isEmpty()) {
            return;
        }
        DiseaseProfile profile = optional.get();
        profile.symptoms().forEach(symptom -> symptom.removeEffects(onlinePlayer));
    }

    public double getTransmissionChance() {
        TransmissionData transmissionChance = this.data.transmissionData();
        if (transmissionChance == null) {
            return 0D;
        }
        return transmissionChance.infectionRatePercent() / 100D;
    }

    public boolean rollTransmission() {
        return Utils.shouldRollPercent(getTransmissionChance());
    }

    public double getInfectionChance() {
        return this.data.infectionData().infectionChancePercent();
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
    public List<Symptom> activeSymptoms(@Nonnull OnlinePlayer onlinePlayer) {
        Optional<DiseaseProfile> optionalProfile = onlinePlayer.keyValueStore().value(KEY_DISEASE_PROFILE_STORE)
                .flatMap(store -> store.value(this.profileKey));
        if (optionalProfile.isEmpty()) {
            return Collections.emptyList();
        }
        DiseaseProfile profile = optionalProfile.get();
        return profile.symptoms();
    }
}

