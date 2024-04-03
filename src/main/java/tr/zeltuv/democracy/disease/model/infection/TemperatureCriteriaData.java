package tr.zeltuv.democracy.disease.model.infection;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.utils.ComparisonOperator;

import javax.annotation.Nonnull;

@ConfigSerializable
public record TemperatureCriteriaData(
        @Setting @Required double temperature,
        @Setting @Required @Nonnull ComparisonOperator comparisonOperator
) implements InfectionCriteriaData {

    @NotNull
    @Override
    public InfectionCriteriaType type() {
        return DefaultInfectionCriteria.TEMPERATURE;
    }
}
