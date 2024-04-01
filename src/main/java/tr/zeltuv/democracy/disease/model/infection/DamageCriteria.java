package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.event.entity.EntityDamageEvent;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.EnumMap;
import java.util.Map;

@ConfigSerializable
public record DamageCriteria(Map<EntityDamageEvent.DamageCause, Double> damageCauses) implements InfectionCriteria {

    public DamageCriteria(Map<EntityDamageEvent.DamageCause, Double> damageCauses) {
        this.damageCauses = Map.copyOf(new EnumMap<>(damageCauses));
    }
}
