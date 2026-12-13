package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@ConfigSerializable
public record DiseaseModelData(
        @Setting @Required @NotNull
        @KeyPattern
        String id,
        @Setting @Required @NotNull
        Component name,
        @Setting @Required @NotNull
        Component description,
        @Setting @Required @NotNull
        Component cureMessage,
        @Setting @Required @NotNull
        Component infectionMessage,
        @Setting @Required @NotNull
        InfectionData infectionData,
        @Setting @Nullable
        TransmissionData transmissionData,
        @Setting @Required @NotNull
        List<SymptomData> symptoms
) {

    public DiseaseModelData(
            @NotNull String id,
            @NotNull Component name,
            @NotNull Component description,
            @NotNull Component cureMessage,
            @NotNull Component infectionMessage,
            @NotNull InfectionData infectionData,
            @Nullable TransmissionData transmissionData,
            @NotNull List<SymptomData> symptoms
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
