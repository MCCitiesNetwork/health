package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@ConfigSerializable
public record SymptomModelData(
        @Setting @Required @NotNull String id,
        @Setting @Required @NotNull Component name,
        @Setting @Required @NotNull Component symptomMessage,
        @Setting @NotNull List<Action> actions,
        @Setting @NotNull List<SoundData> sounds
) {
}
