package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.disease.infection.BiomeInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Set;

@ConfigSerializable
public record BiomeData(@Setting @Required @NotNull Set<Biome> allowedBiomes) implements InfectionCriteriaData {

    public BiomeData {
        if (allowedBiomes.isEmpty()) {
            throw new IllegalArgumentException("allowed-biomes is empty");
        }
        allowedBiomes = Set.copyOf(allowedBiomes);
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new BiomeInfectionCriteria(this);
    }
}
