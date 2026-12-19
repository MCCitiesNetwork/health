package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.TemperatureInfectionCriteria;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record TemperatureData(
        @Setting @Required double temperature,
        @Setting("operator") @Required @NotNull ComparisonOperator comparisonOperator
) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new TemperatureInfectionCriteria(this);
    }
}
