package com.minecraftcitiesnetwork.health.database;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final Map<String, SymptomHolderData> diseases;
    private final Map<String, SymptomHolderData> treatments;
    private final Map<String, VaccineRecord> vaccines;
    private final Map<String, Integer> bloodstream;

    public PlayerData(@Nonnull UUID uuid) {
        this(uuid, Collections.emptySet(), Collections.emptySet(), Collections.emptySet(), Collections.emptyMap());
    }

    public PlayerData(@Nonnull UUID uuid,
                      @Nonnull Collection<SymptomHolderData> diseases,
                      @Nonnull Collection<SymptomHolderData> treatments,
                      @Nonnull Collection<VaccineRecord> vaccines) {
        this(uuid, diseases, treatments, vaccines, Collections.emptyMap());
    }

    public PlayerData(@Nonnull UUID uuid,
                      @Nonnull Collection<SymptomHolderData> diseases,
                      @Nonnull Collection<SymptomHolderData> treatments,
                      @Nonnull Collection<VaccineRecord> vaccines,
                      @Nonnull Map<String, Integer> bloodstream) {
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
        for (Map.Entry<String, Integer> entry : bloodstream.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                this.bloodstream.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public PlayerData(@Nonnull PlayerData other) {
        this.uuid = other.uuid();
        this.diseases = new HashMap<>(other.diseases);
        this.treatments = new HashMap<>(other.treatments);
        for (Map.Entry<String, SymptomHolderData> entry : this.diseases.entrySet()) {
            entry.setValue(new SymptomHolderData(entry.getValue()));
        }
        for (Map.Entry<String, SymptomHolderData> entry : this.treatments.entrySet()) {
            entry.setValue(new SymptomHolderData(entry.getValue()));
        }
        this.vaccines = new HashMap<>(other.vaccines);
        this.bloodstream = new HashMap<>(other.bloodstream);
    }

    @Nonnull
    public UUID uuid() {
        return this.uuid;
    }

    @Nonnull
    public Collection<SymptomHolderData> diseases() {
        return List.copyOf(this.diseases.values());
    }

    @Nonnull
    public Collection<SymptomHolderData> treatmentSideEffects() {
        return List.copyOf(this.treatments.values());
    }

    @Nonnull
    public Map<String, SymptomHolderData> diseaseData() {
        return Map.copyOf(this.diseases);
    }

    public Map<String, SymptomHolderData> treatmentData() {
        return Map.copyOf(this.treatments);
    }

    @Nonnull
    public Map<String, VaccineRecord> vaccines() {
        return Map.copyOf(this.vaccines);
    }

    public void addDisease(@Nonnull String disease) {
        this.diseases.computeIfAbsent(disease, SymptomHolderData::new);
    }

    public void addTreatment(@Nonnull String treatment) {
        this.treatments.computeIfAbsent(treatment, SymptomHolderData::new);
    }

    public void addDiseaseSymptoms(@Nonnull String disease, @Nonnull Collection<String> symptoms) {
        this.diseases.computeIfAbsent(disease, SymptomHolderData::new).addSymptoms(symptoms);
    }

    public void addTreatmentSymptoms(@Nonnull String treatment, @Nonnull Collection<String> symptoms) {
        this.treatments.computeIfAbsent(treatment, SymptomHolderData::new).addSymptoms(symptoms);
    }

    public void removeDisease(@Nonnull String disease) {
        this.diseases.remove(disease);
    }

    public void removeTreatment(@Nonnull String treatment) {
        this.treatments.remove(treatment);
    }

    public void removeTreatmentSymptom(@Nonnull String treatment, @Nonnull String symptom) {
        SymptomHolderData symptomHolderData = this.treatments.get(treatment);
        if (symptomHolderData != null) {
            symptomHolderData.removeSymptom(symptom);
            if (symptomHolderData.isEmpty()) {
                this.treatments.remove(treatment);
            }
        }
    }

    public void removeDiseaseSymptom(@Nonnull String disease, @Nonnull String symptom) {
        SymptomHolderData symptomHolderData = this.diseases.get(disease);
        if (symptomHolderData != null) {
            symptomHolderData.removeSymptom(symptom);
            if (symptomHolderData.isEmpty()) {
                this.diseases.remove(disease);
            }
        }
    }

    public void clearDiseaseSymptoms(@Nonnull String disease) {
        SymptomHolderData symptomHolderData = this.diseases.get(disease);
        if (symptomHolderData != null) {
            symptomHolderData.clearSymptoms();
        }
    }

    public void clearTreatmentSymptoms(@Nonnull String treatment) {
        SymptomHolderData symptomHolderData = this.treatments.get(treatment);
        if (symptomHolderData != null) {
            symptomHolderData.clearSymptoms();
        }
    }

    public void clearDiseases() {
        this.diseases.clear();
    }

    public void clearTreatments() {
        this.treatments.clear();
    }

    @Nonnull
    public Optional<VaccineRecord> vaccine(@Nonnull String vaccineId) {
        return Optional.ofNullable(this.vaccines.get(vaccineId));
    }

    public void addVaccine(@Nonnull VaccineRecord vaccine) {
        this.vaccines.put(vaccine.vaccineId(), vaccine);
    }

    public void removeVaccine(@Nonnull String vaccine) {
        this.vaccines.remove(vaccine);
    }

    public void clearVaccines() {
        this.vaccines.clear();
    }

    @Nonnull
    public Map<String, Integer> bloodstream() {
        return Map.copyOf(this.bloodstream);
    }

    public int bloodstreamLevel(@Nonnull String treatmentId) {
        Integer value = this.bloodstream.get(treatmentId);
        return value == null ? 0 : value;
    }

    public void setBloodstreamLevel(@Nonnull String treatmentId, int amount) {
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

