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
        @Setting("yaw") float volume,
        @Setting float pitch
) {

    public int intervalTicks() {
        return Tick.tick().fromDuration(this.interval);
    }
}
