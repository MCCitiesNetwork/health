package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@ConfigSerializable
public record ConsumptionCriteria(Set<Material> items) implements InfectionCriteria {

    public ConsumptionCriteria(Set<Material> items) {
        this.items = Set.copyOf(new HashSet<>(items));
    }

}
