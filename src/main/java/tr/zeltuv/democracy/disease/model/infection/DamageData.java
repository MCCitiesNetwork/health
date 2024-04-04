package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.infection.DamageInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.EnumMap;
import java.util.Map;

@ConfigSerializable
public record DamageData(
        @Setting @Required @Nonnull Map<EntityDamageEvent.DamageCause, Double> damageCauses
) implements InfectionCriteriaData {

    public DamageData(Map<EntityDamageEvent.DamageCause, Double> damageCauses) {
        this.damageCauses = Map.copyOf(new EnumMap<>(damageCauses));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.DAMAGE;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new DamageInfectionCriteria(this);
    }
}
