package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.EntityProximityCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Map;

@ConfigSerializable
public record EntityProximityData(
        @Setting("proximities") @Required @NotNull Map<EntityType, Integer> entityProximities
) implements InfectionCriteriaData {

    public EntityProximityData {
        if (entityProximities.isEmpty()) {
            throw new IllegalArgumentException("proximities is empty");
        }
        entityProximities.forEach((entityType, proximity) -> {
            if (proximity <= 0) {
                throw new IllegalArgumentException("Invalid proximity for " + entityType + ": " + proximity);
            }
        });
        entityProximities = Map.copyOf(entityProximities);
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new EntityProximityCriteria(this);
    }
}
