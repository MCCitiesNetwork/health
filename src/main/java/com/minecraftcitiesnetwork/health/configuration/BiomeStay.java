package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import javax.annotation.Nullable;
import java.time.Duration;

@ConfigSerializable
public record BiomeStay(
        @Setting("interval") @Nullable String intervalRaw,
        @Setting @Required double temperature
) {

    public Duration interval() {
        return DurationParser.parseOrFallback(this.intervalRaw, Duration.ZERO);
    }

    public int intervalSeconds() {
        return (int) interval().getSeconds();
    }
}
