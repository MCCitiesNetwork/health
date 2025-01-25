package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.MobDamageInfectionCriteria;

import javax.annotation.Nonnull;
import java.util.Set;


public record MobDamageData(
        @Nonnull Set<EntityType> entityTypes,
        double damageMinThreshold
) implements InfectionCriteriaData {

    public MobDamageData(@Nonnull Set<EntityType> entityTypes, double damageMinThreshold) {
        this.entityTypes = Set.copyOf(entityTypes);
        this.damageMinThreshold = damageMinThreshold;
    }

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
