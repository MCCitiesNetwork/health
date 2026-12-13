package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.BadTreatmentInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;

import java.util.Set;

public record BadTreatmentData(@NotNull Set<String> applicableTreatments) implements InfectionCriteriaData {

    public BadTreatmentData(@NotNull Set<String> applicableTreatments) {
        this.applicableTreatments = Set.copyOf(applicableTreatments);
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.BAD_TREATMENT;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new BadTreatmentInfectionCriteria(this);
    }
}
