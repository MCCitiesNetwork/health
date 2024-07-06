package tr.zeltuv.democracy.disease.model.infection;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.infection.ConsumptionInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

public record ConsumptionData(@Nonnull Set<Material> items) implements InfectionCriteriaData {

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
