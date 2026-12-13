package com.minecraftcitiesnetwork.health.utils.model;

import io.papermc.paper.util.Tick;
import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

@ConfigSerializable
public record SoundData(
        @Setting @Required @NotNull Duration interval,
        @Setting @Required @NotNull Sound sound,
        @Setting float yaw,
        @Setting float pitch
) {

    public int intervalTicks() {
        int ticks = Tick.tick().fromDuration(this.interval);
        if (ticks <= 0) {
            throw new IllegalStateException(
                    "Sound interval must be positive (got " + ticks + " ticks)");
        }
        return ticks;
    }
}
