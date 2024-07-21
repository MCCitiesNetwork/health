package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.model.infection.InfectionData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

@ConfigSerializable
public record DiseaseData(
        @Setting @Required @Nonnull
        String id,
        @Setting @Required @Nonnull
        Component name,
        @Setting @Required @Nonnull
        Component description,
        @Setting @Required @Nonnull
        Component cureMessage,
        @Setting @Required @Nonnull
        Component infectionMessage,
        @Setting @Required @Nonnull
        Component symptomsMessage,
        @Setting @Required @Nonnull
        InfectionData infectionData,
        @Setting @Nullable
        TransmissionData transmissionData,
        @Setting @Required @Nonnull
        List<String> symptoms
) {

    public DiseaseData(
            @Nonnull String id,
            @Nonnull Component name,
            @Nonnull Component description,
            @Nonnull Component cureMessage,
            @Nonnull Component infectionMessage,
            @Nonnull Component symptomsMessage,
            @Nonnull InfectionData infectionData,
            @Nullable TransmissionData transmissionData,
            @Nonnull List<String> symptoms
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cureMessage = cureMessage;
        this.infectionMessage = infectionMessage;
        this.symptomsMessage = symptomsMessage;
        this.infectionData = infectionData;
        this.transmissionData = transmissionData;
        this.symptoms = List.copyOf(symptoms);
    }
}
