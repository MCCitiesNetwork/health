package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.DamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Map;

@ConfigSerializable
public record DamageData(
        @Setting("damage-thresholds") @Required @NotNull Map<EntityDamageEvent.DamageCause, Double> damageCauses
) implements InfectionCriteriaData {

    public DamageData {
        if (damageCauses.isEmpty()) {
            throw new IllegalArgumentException("damage-thresholds is empty");
        }
        damageCauses.forEach((cause, threshold) -> {
            if (threshold <= 0) {
                throw new IllegalArgumentException("Invalid damage threshold for " + cause + ": " + threshold);
            }
        });
        damageCauses = Map.copyOf(damageCauses);
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new DamageInfectionCriteria(this);
    }
}
