package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

public record ContagionSpreadData(
        @Setting @Required double spreadChancePercent,
        @Setting @Required int spreadRadius
) {

}
