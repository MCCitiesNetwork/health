package tr.zeltuv.democracy.disease.model.infection;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.infection.TemperatureInfectionCriteria;
import tr.zeltuv.democracy.utils.model.ComparisonOperator;

import javax.annotation.Nonnull;

@ConfigSerializable
public record TemperatureData(
        @Setting @Required double temperature,
        @Setting @Required @Nonnull ComparisonOperator comparisonOperator
) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.TEMPERATURE;
    }

    @NotNull
    @Override
    public InfectionCriteria createCriteria() {
        return new TemperatureInfectionCriteria(this);
    }
}
