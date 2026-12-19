package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

@ConfigSerializable
public record BiomeStay(
        @Setting @Nullable Duration interval,
        @Setting @Required double temperature
) {

    public int intervalSeconds() {
        return this.interval == null ? 0 : (int) this.interval.getSeconds();
    }
}
