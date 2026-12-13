package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import org.jetbrains.annotations.NotNull;


public interface InfectionCriteriaData {

    @NotNull
    InfectionCriteriaType type();

    @NotNull
    InfectionCriteria createCriteria();

}
