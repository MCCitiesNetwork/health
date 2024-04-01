package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;

@ConfigSerializable
public record DiseaseData(
        @Setting @Required @Nonnull
        String id,
        @Setting @Required @Nonnull
        Component name,
        @Setting @Required @Nonnull
        Component description,
        @Setting @Required @Nonnull
        InfectionData infectionData,
        @Setting @Required
        double infectionChancePercent
) {


}
