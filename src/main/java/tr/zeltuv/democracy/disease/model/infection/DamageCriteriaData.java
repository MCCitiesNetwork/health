package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.EnumMap;
import java.util.Map;

@ConfigSerializable
public record DamageCriteriaData(
        @Setting @Required @Nonnull Map<EntityDamageEvent.DamageCause, Double> damageCauses
) implements InfectionCriteriaData {

    public DamageCriteriaData(Map<EntityDamageEvent.DamageCause, Double> damageCauses) {
        this.damageCauses = Map.copyOf(new EnumMap<>(damageCauses));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.DAMAGE;
    }
}
