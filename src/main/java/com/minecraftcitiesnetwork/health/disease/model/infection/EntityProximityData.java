package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.EntityProximityCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

@ConfigSerializable
public record EntityProximityData(@Setting @Required @Nonnull Map<EntityType, Integer> entityProximities)
        implements InfectionCriteriaData {

    public EntityProximityData(@Nonnull Map<EntityType, Integer> entityProximities) {
        this.entityProximities = Map.copyOf(new HashMap<>(entityProximities));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.ENTITY_PROXIMITY;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new EntityProximityCriteria(this);
    }
}
