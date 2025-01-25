package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.infection.BiomeInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

public record BiomeData(@Nonnull Set<Biome> allowedBiomes) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.BIOME;
    }

    public BiomeData(@Nonnull Set<Biome> allowedBiomes) {
        this.allowedBiomes = Set.copyOf(new HashSet<>(allowedBiomes));
    }

    @NotNull
    @Override
    public BiomeInfectionCriteria createCriteria() {
        return new BiomeInfectionCriteria(this);
    }
}
