package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.EntityProximityCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

@ConfigSerializable
public record EntityProximityData(@Setting @Required @Nonnull Map<EntityType, Integer> entityProximities)
        implements InfectionCriteriaData {

    public EntityProximityData(@Nonnull Map<EntityType, Integer> entityProximities) {
        this.entityProximities = Map.copyOf(new HashMap<>(entityProximities));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.ENTITY_PROXIMITY;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new EntityProximityCriteria(this);
    }
}
