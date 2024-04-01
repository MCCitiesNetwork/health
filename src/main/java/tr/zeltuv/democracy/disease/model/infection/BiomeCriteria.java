package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.block.Biome;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import javax.annotation.Nonnull;
import java.util.EnumSet;
import java.util.Set;

@ConfigSerializable
public record BiomeCriteria(Set<Biome> allowedBiomes) implements InfectionCriteria {

    public BiomeCriteria(@Nonnull Set<Biome> allowedBiomes) {
        this.allowedBiomes = Set.copyOf(EnumSet.copyOf(allowedBiomes));
    }

}
