package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record ContagionSpreadData(
        @Setting @Required double spreadChancePercent,
        @Setting @Required int spreadRadius
) {

}
