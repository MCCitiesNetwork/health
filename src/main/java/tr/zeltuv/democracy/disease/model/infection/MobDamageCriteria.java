package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import javax.annotation.Nonnull;

@ConfigSerializable
public record MobDamageCriteria(@Nonnull EntityType entityType, double damage) implements InfectionCriteria {

}
