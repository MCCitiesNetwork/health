package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.DamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;

import java.util.EnumMap;
import java.util.Map;

public record DamageData(@NotNull Map<EntityDamageEvent.DamageCause, Double> damageCauses)
        implements InfectionCriteriaData {

    public DamageData(@NotNull Map<EntityDamageEvent.DamageCause, Double> damageCauses) {
        this.damageCauses = Map.copyOf(new EnumMap<>(damageCauses));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.DAMAGE;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new DamageInfectionCriteria(this);
    }
}
