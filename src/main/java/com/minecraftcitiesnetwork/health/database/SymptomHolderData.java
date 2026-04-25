package com.minecraftcitiesnetwork.health.database;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class SymptomHolderData {

    private final String modelId;

    private final Set<String> symptoms;

    public SymptomHolderData(@Nonnull SymptomHolderData other) {
        this.modelId = other.modelId;
        this.symptoms = new HashSet<>(other.symptoms);
    }

    public SymptomHolderData(@Nonnull String modelId) {
        this.modelId = modelId;
        this.symptoms = new HashSet<>();
    }

    public SymptomHolderData(@Nonnull String modelId, @Nonnull Set<String> symptoms) {
        this.modelId = modelId;
        this.symptoms = new HashSet<>(symptoms);
    }

    @Nonnull
    public String modelId() {
        return this.modelId;
    }

    @Nonnull
    public Set<String> symptoms() {
        return Set.copyOf(this.symptoms);
    }

    public void addSymptom(@Nonnull String symptom) {
        this.symptoms.add(symptom);
    }

    public void addSymptoms(@Nonnull Collection<String> symptoms) {
        this.symptoms.addAll(symptoms);
    }

    public void removeSymptom(@Nonnull String symptom) {
        this.symptoms.remove(symptom);
    }

    public void removeSymptoms(@Nonnull Collection<String> symptoms) {
        this.symptoms.removeAll(symptoms);
    }

    public void clearSymptoms() {
        this.symptoms.clear();
    }

    public boolean isEmpty() {
        return this.symptoms.isEmpty();
    }

}
