package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.BiomeInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;

import java.util.HashSet;
import java.util.Set;

public record BiomeData(@NotNull Set<Biome> allowedBiomes) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.BIOME;
    }

    public BiomeData(@NotNull Set<Biome> allowedBiomes) {
        this.allowedBiomes = Set.copyOf(new HashSet<>(allowedBiomes));
    }

    @NotNull
    @Override
    public BiomeInfectionCriteria createCriteria() {
        return new BiomeInfectionCriteria(this);
    }
}
