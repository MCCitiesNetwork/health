package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.ConsumptionInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Set;

@ConfigSerializable
public record ConsumptionData(
        @Setting("minecraft-items") @NotNull Set<Material> items,
        @Setting @NotNull Set<String> nexoItems
) implements InfectionCriteriaData {

    public ConsumptionData {
        if (items.isEmpty() && nexoItems.isEmpty()) {
            throw new IllegalArgumentException("At least one of minecraft-items or nexo-items must be given");
        }
        items = Set.copyOf(items);
        nexoItems = Set.copyOf(nexoItems);
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new ConsumptionInfectionCriteria(this);
    }
}
