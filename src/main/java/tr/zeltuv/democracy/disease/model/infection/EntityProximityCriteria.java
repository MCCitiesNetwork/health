package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

@ConfigSerializable
public record EntityProximityCriteria(@Setting @Required @Nonnull Map<EntityType, Integer> entityProximities)
        implements InfectionCriteria {

    public EntityProximityCriteria(@Nonnull Map<EntityType, Integer> entityProximities) {
        this.entityProximities = Map.copyOf(new HashMap<>(entityProximities));
    }
}
