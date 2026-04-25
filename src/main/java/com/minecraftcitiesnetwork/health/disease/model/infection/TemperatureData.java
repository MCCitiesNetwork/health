package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.TemperatureInfectionCriteria;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;

import javax.annotation.Nonnull;

@ConfigSerializable
public record TemperatureData(
        @Setting @Required double temperature,
        @Setting @Required @Nonnull ComparisonOperator comparisonOperator
) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.TEMPERATURE;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new TemperatureInfectionCriteria(this);
    }
}
