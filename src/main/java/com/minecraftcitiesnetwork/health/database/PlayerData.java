package com.minecraftcitiesnetwork.health.database;

import java.util.Set;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final Map<String, SymptomHolderData> diseases;
    private final Map<String, SymptomHolderData> treatments;
    private final Map<String, VaccineRecord> vaccines;
    private final Map<String, Integer> bloodstream;

    public PlayerData(@NotNull UUID uuid) {
        this(uuid, Collections.emptySet(), Collections.emptySet(), Collections.emptySet(), Collections.emptyMap());
    }

    public PlayerData(@NotNull UUID uuid,
                      @NotNull Collection<SymptomHolderData> diseases,
                      @NotNull Collection<SymptomHolderData> treatments,
                      @NotNull Collection<VaccineRecord> vaccines,
                      @NotNull Map<String, Integer> bloodstream) {
        this.uuid = uuid;
        this.diseases = HashMap.newHashMap(diseases.size());
        this.treatments = HashMap.newHashMap(treatments.size());
        this.vaccines = HashMap.newHashMap(vaccines.size());
        this.bloodstream = HashMap.newHashMap(bloodstream.size());
        for (VaccineRecord vaccineRecord : vaccines) {
            this.vaccines.put(vaccineRecord.vaccineId(), vaccineRecord);
        }
        for (SymptomHolderData symptomHolderData : diseases) {
            this.diseases.put(symptomHolderData.modelId(), new SymptomHolderData(symptomHolderData));
        }
        for (SymptomHolderData symptomHolderData : treatments) {
            this.treatments.put(symptomHolderData.modelId(), new SymptomHolderData(symptomHolderData));
        }
        bloodstream.forEach(this::setBloodstreamLevel);
    }

    public PlayerData(@NotNull PlayerData other) {
        this(other.uuid, other.diseases.values(), other.treatments.values(), other.vaccines.values(), other.bloodstream);
    }

    @NotNull
    public UUID uuid() {
        return this.uuid;
    }

    @NotNull
    public Map<String, SymptomHolderData> diseaseData() {
        return Map.copyOf(this.diseases);
    }

    public Map<String, SymptomHolderData> treatmentData() {
        return Map.copyOf(this.treatments);
    }

    @NotNull
    public Map<String, VaccineRecord> vaccines() {
        return Map.copyOf(this.vaccines);
    }

    /** Ids of the symptoms the player has from {@code disease}. */
    @NotNull
    public Set<String> diseaseSymptoms(@NotNull String disease) {
        return symptoms(this.diseases, disease);
    }

    /** Ids of the symptoms the player has from {@code treatment}. */
    @NotNull
    public Set<String> treatmentSymptoms(@NotNull String treatment) {
        return symptoms(this.treatments, treatment);
    }

    @NotNull
    private static Set<String> symptoms(@NotNull Map<String, SymptomHolderData> holders, @NotNull String id) {
        SymptomHolderData holder = holders.get(id);
        return holder == null ? Set.of() : holder.symptoms();
    }

    public void addTreatment(@NotNull String treatment) {
        this.treatments.computeIfAbsent(treatment, SymptomHolderData::new);
    }

    public void addDiseaseSymptoms(@NotNull String disease, @NotNull Collection<String> symptoms) {
        this.diseases.computeIfAbsent(disease, SymptomHolderData::new).addSymptoms(symptoms);
    }

    public void addTreatmentSymptoms(@NotNull String treatment, @NotNull Collection<String> symptoms) {
        this.treatments.computeIfAbsent(treatment, SymptomHolderData::new).addSymptoms(symptoms);
    }

    public void removeDisease(@NotNull String disease) {
        this.diseases.remove(disease);
    }

    public void removeTreatmentSymptom(@NotNull String treatment, @NotNull String symptom) {
        SymptomHolderData symptomHolderData = this.treatments.get(treatment);
        if (symptomHolderData != null) {
            symptomHolderData.removeSymptom(symptom);
            if (symptomHolderData.isEmpty()) {
                this.treatments.remove(treatment);
            }
        }
    }

    public void clearDiseases() {
        this.diseases.clear();
    }

    public void clearTreatments() {
        this.treatments.clear();
    }

    @NotNull
    public Optional<VaccineRecord> vaccine(@NotNull String vaccineId) {
        return Optional.ofNullable(this.vaccines.get(vaccineId));
    }

    public void addVaccine(@NotNull VaccineRecord vaccine) {
        this.vaccines.put(vaccine.vaccineId(), vaccine);
    }

    public void removeVaccine(@NotNull String vaccine) {
        this.vaccines.remove(vaccine);
    }

    @NotNull
    public Map<String, Integer> bloodstream() {
        return Map.copyOf(this.bloodstream);
    }

    public int bloodstreamLevel(@NotNull String treatmentId) {
        Integer value = this.bloodstream.get(treatmentId);
        return value == null ? 0 : value;
    }

    public void setBloodstreamLevel(@NotNull String treatmentId, int amount) {
        if (amount <= 0) {
            this.bloodstream.remove(treatmentId);
            return;
        }
        this.bloodstream.put(treatmentId, amount);
    }

    public void clearBloodstream() {
        this.bloodstream.clear();
    }
}

