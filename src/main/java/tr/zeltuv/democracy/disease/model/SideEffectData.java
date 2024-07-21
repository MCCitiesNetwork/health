package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;

@ConfigSerializable
public record SideEffectData(
        @Setting @Required @Nonnull String symptomId,
        @Setting @Required double duration,
        @Setting @Required double chancePercent,
        @Setting @Required SideEffectCause cause
) {

}
