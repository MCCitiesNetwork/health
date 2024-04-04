package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.infection.ConsumptionInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

@ConfigSerializable
public record ConsumptionData(@Setting @Required @Nonnull Set<Material> items)
        implements InfectionCriteriaData
{

    public ConsumptionData(Set<Material> items) {
        this.items = Set.copyOf(new HashSet<>(items));
    }

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.CONSUMPTION;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new ConsumptionInfectionCriteria(this);
    }
}
