package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;

public interface InfectionCriteriaData {

    @Nonnull
    InfectionCriteriaType type();

    @Nonnull
    InfectionCriteria createCriteria();

}
