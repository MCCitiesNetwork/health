package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record InfectionData(@Nonnull List<InfectionCriteria> infectionCriteria) {


}
