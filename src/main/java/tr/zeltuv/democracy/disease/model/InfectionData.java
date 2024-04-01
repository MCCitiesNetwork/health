package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteria;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record InfectionData(@Setting @Required @Nonnull List<InfectionCriteria> infectionCriteria) {


}
