package com.minecraftcitiesnetwork.health.disease.infection;

import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import org.jetbrains.annotations.NotNull;

/** The values an infection criterion's {@code type} can take, with the settings each one reads. */
public enum DefaultInfectionCriteria {

    BIOME(BiomeData.class),
    CONSUMPTION(ConsumptionData.class),
    DAMAGE(DamageData.class),
    ENTITY_PROXIMITY(EntityProximityData.class),
    MOB_DAMAGE(MobDamageData.class),
    TEMPERATURE(TemperatureData.class);

    private final Class<? extends InfectionCriteriaData> dataClass;

    DefaultInfectionCriteria(@NotNull Class<? extends InfectionCriteriaData> dataClass) {
        this.dataClass = dataClass;
    }

    @NotNull
    public Class<? extends InfectionCriteriaData> dataClass() {
        return this.dataClass;
    }
}
