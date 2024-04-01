package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;

@ConfigSerializable
public record MobDamageCriteria(@Setting @Required @Nonnull EntityType entityType,
                                @Setting @Required double damage) implements InfectionCriteria {

}
