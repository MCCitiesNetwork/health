package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class SymptomHolderData {

    private final String modelId;

    private final Set<String> symptoms;

    public SymptomHolderData(@NotNull SymptomHolderData other) {
        this.modelId = other.modelId;
        this.symptoms = new HashSet<>(other.symptoms);
    }

    public SymptomHolderData(@NotNull String modelId) {
        this.modelId = modelId;
        this.symptoms = new HashSet<>();
    }

    public SymptomHolderData(@NotNull String modelId, @NotNull Set<String> symptoms) {
        this.modelId = modelId;
        this.symptoms = new HashSet<>(symptoms);
    }

    @NotNull
    public String modelId() {
        return this.modelId;
    }

    @NotNull
    public Set<String> symptoms() {
        return Set.copyOf(this.symptoms);
    }

    public void addSymptom(@NotNull String symptom) {
        this.symptoms.add(symptom);
    }

    public void addSymptoms(@NotNull Collection<String> symptoms) {
        this.symptoms.addAll(symptoms);
    }

    public void removeSymptom(@NotNull String symptom) {
        this.symptoms.remove(symptom);
    }

    public void removeSymptoms(@NotNull Collection<String> symptoms) {
        this.symptoms.removeAll(symptoms);
    }

    public void clearSymptoms() {
        this.symptoms.clear();
    }

    public boolean isEmpty() {
        return this.symptoms.isEmpty();
    }

}
