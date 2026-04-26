package com.minecraftcitiesnetwork.health.utils.model;

import io.papermc.paper.util.Tick;
import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import javax.annotation.Nonnull;
import java.time.Duration;

@ConfigSerializable
public record SoundData(
        @Setting("interval") @Required @Nonnull String intervalRaw,
        @Setting @Required @Nonnull Sound sound,
        @Setting float yaw,
        @Setting float pitch
) {

    public int intervalTicks() {
        int ticks = Tick.tick().fromDuration(interval());
        if (ticks <= 0) {
            throw new IllegalStateException(
                    "Sound interval must be positive (got " + ticks + " ticks)");
        }
        return ticks;
    }

    @Nonnull
    public Duration interval() {
        return DurationParser.parse(this.intervalRaw);
    }
}
