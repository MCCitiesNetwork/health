package com.minecraftcitiesnetwork.health.disease.model;

import com.minecraftcitiesnetwork.health.utils.Utils;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;


@ConfigSerializable
public record SymptomData(
        @Setting @Required @NotNull String id,
        @Setting @Required double chancePercent) {

    public SymptomData {
        Utils.requirePercent(chancePercent, "chance-percent");
    }
}
