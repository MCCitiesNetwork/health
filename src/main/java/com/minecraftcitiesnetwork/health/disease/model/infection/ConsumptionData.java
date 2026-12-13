package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.ConsumptionInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;

import java.util.Set;

public record ConsumptionData(
        @NotNull Set<Material> items,
        @NotNull Set<String> nexoItems
) implements InfectionCriteriaData {

    public ConsumptionData(@NotNull Set<Material> items, @NotNull Set<String> nexoItems) {
        this.items = Set.copyOf(items);
        this.nexoItems = Set.copyOf(nexoItems);
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.CONSUMPTION;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new ConsumptionInfectionCriteria(this);
    }
}
