package com.minecraftcitiesnetwork.health.database;

import java.util.Set;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    // Model id to the ids of the symptoms the player has from it. A disease may have given them none.
    private final Map<String, Set<String>> diseases = new HashMap<>();
    private final Map<String, Set<String>> treatments = new HashMap<>();
    private final Map<String, VaccineRecord> vaccines = new HashMap<>();
    private final Map<String, Integer> bloodstream = new HashMap<>();

    public PlayerData(@NotNull UUID uuid) {
        this.uuid = uuid;
    }

    /** A copy that later changes to {@code other} do not reach. */
    public PlayerData(@NotNull PlayerData other) {
        this(other.uuid);
        other.diseases.forEach((id, symptoms) -> this.diseases.put(id, new HashSet<>(symptoms)));
        other.treatments.forEach((id, symptoms) -> this.treatments.put(id, new HashSet<>(symptoms)));
        this.vaccines.putAll(other.vaccines);
        this.bloodstream.putAll(other.bloodstream);
    }

    @NotNull
    public UUID uuid() {
        return this.uuid;
    }

    @NotNull
    public Map<String, Set<String>> diseaseData() {
        return Map.copyOf(this.diseases);
    }

    @NotNull
    public Map<String, Set<String>> treatmentData() {
        return Map.copyOf(this.treatments);
    }

    @NotNull
    public Map<String, VaccineRecord> vaccines() {
        return Map.copyOf(this.vaccines);
    }

    /** Ids of the symptoms the player has from {@code disease}. */
    @NotNull
    public Set<String> diseaseSymptoms(@NotNull String disease) {
        return Set.copyOf(this.diseases.getOrDefault(disease, Set.of()));
    }

    /** Ids of the symptoms the player has from {@code treatment}. */
    @NotNull
    public Set<String> treatmentSymptoms(@NotNull String treatment) {
        return Set.copyOf(this.treatments.getOrDefault(treatment, Set.of()));
    }

    public boolean hasDisease(@NotNull String disease) {
        return this.diseases.containsKey(disease);
    }

    public void addDiseaseSymptoms(@NotNull String disease, @NotNull Collection<String> symptoms) {
        this.diseases.computeIfAbsent(disease, unused -> new HashSet<>()).addAll(symptoms);
    }

    public void addTreatmentSymptoms(@NotNull String treatment, @NotNull Collection<String> symptoms) {
        this.treatments.computeIfAbsent(treatment, unused -> new HashSet<>()).addAll(symptoms);
    }

    public void removeDisease(@NotNull String disease) {
        this.diseases.remove(disease);
    }

    public void removeTreatmentSymptom(@NotNull String treatment, @NotNull String symptom) {
        this.treatments.computeIfPresent(treatment, (unused, symptoms) -> {
            symptoms.remove(symptom);
            return symptoms.isEmpty() ? null : symptoms;
        });
    }

    public void clearDiseases() {
        this.diseases.clear();
    }

    public void clearTreatments() {
        this.treatments.clear();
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
