package tr.zeltuv.democracy.disease.model.infection;

import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

public record ContagionProximityCriteria(@Setting @Required double spreadChancePercent,
                                         @Setting @Required int radius) implements InfectionCriteria {
}
