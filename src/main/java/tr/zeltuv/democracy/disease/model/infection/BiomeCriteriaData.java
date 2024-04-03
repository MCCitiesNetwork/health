package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

@ConfigSerializable
public record BiomeCriteriaData(@Setting @Required @Nonnull Set<Biome> allowedBiomes) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.BIOME;
    }

    public BiomeCriteriaData(@Nonnull Set<Biome> allowedBiomes) {
        this.allowedBiomes = Set.copyOf(new HashSet<>(allowedBiomes));
    }

}
