package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.MobDamageInfectionCriteria;

import javax.annotation.Nonnull;

@ConfigSerializable
public record MobDamageData(
        @Setting @Required @Nonnull EntityType entityType,
        @Setting @Required double damageMinThreshold
) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.MOB_DAMAGE;
    }

    @NotNull
    @Override
    public MobDamageInfectionCriteria createCriteria() {
        return new MobDamageInfectionCriteria(this);
    }
}
