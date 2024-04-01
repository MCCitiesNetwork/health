package tr.zeltuv.democracy.disease.model.infection;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import tr.zeltuv.democracy.utils.ComparisonOperator;

import javax.annotation.Nonnull;

@ConfigSerializable
public record TemperatureInfection(double temperature, @Nonnull ComparisonOperator comparisonOperator)
        implements InfectionCriteria {

}
