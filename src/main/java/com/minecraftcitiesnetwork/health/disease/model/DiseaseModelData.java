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

    public DiseaseModelData {
        symptoms = List.copyOf(symptoms);
    }
}
