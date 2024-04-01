package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import javax.annotation.Nonnull;
import java.util.EnumMap;
import java.util.Map;

@ConfigSerializable
public record EntityProximityCriteria(@Nonnull Map<EntityType, Integer> entityProximities)
        implements InfectionCriteria {

    public EntityProximityCriteria(@Nonnull Map<EntityType, Integer> entityProximities) {
        this.entityProximities = Map.copyOf(new EnumMap<>(entityProximities));
    }
}
