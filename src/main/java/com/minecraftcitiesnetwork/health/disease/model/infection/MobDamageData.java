package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.MobDamageInfectionCriteria;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Set;

@ConfigSerializable
public record MobDamageData(
        @Setting("entities") @Required @NotNull Set<EntityType> entityTypes,
        @Setting("damage-threshold") @Required double damageMinThreshold
) implements InfectionCriteriaData {

    public MobDamageData {
        if (entityTypes.isEmpty()) {
            throw new IllegalArgumentException("entities is empty");
        }
        if (damageMinThreshold <= 0) {
            throw new IllegalArgumentException("Invalid damage-threshold: " + damageMinThreshold);
        }
        entityTypes = Set.copyOf(entityTypes);
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new MobDamageInfectionCriteria(this);
    }
}
