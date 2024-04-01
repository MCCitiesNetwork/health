package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record DiseaseData(
        String id,
        String name,
        Component description,
        InfectionData infectionData,
        double infectionChancePercent
) {


}
