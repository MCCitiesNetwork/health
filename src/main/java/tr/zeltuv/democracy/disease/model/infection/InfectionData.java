package tr.zeltuv.democracy.disease.model.infection;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record InfectionData(
        @Setting @Required double infectionChancePercent,
        @Setting @Required @Nonnull List<InfectionCriteriaData> infectionCriterionData) {


    public InfectionData(double infectionChancePercent, @Nonnull List<InfectionCriteriaData> infectionCriterionData) {
        this.infectionChancePercent = infectionChancePercent;
        this.infectionCriterionData = List.copyOf(infectionCriterionData);
    }

}
