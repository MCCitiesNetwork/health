package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

@ConfigSerializable
public record DiseaseModelData(
        @Setting @Required @Nonnull
        @KeyPattern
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
        InfectionData infectionData,
        @Setting @Nullable
        TransmissionData transmissionData,
        @Setting @Required @Nonnull
        List<SymptomData> symptoms
) {

    public DiseaseModelData(
            @Nonnull String id,
            @Nonnull Component name,
            @Nonnull Component description,
            @Nonnull Component cureMessage,
            @Nonnull Component infectionMessage,
            @Nonnull InfectionData infectionData,
            @Nullable TransmissionData transmissionData,
            @Nonnull List<SymptomData> symptoms
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cureMessage = cureMessage;
        this.infectionMessage = infectionMessage;
        this.infectionData = infectionData;
        this.transmissionData = transmissionData;
        this.symptoms = List.copyOf(symptoms);
    }
}
