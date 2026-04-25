package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import javax.annotation.Nonnull;

@ConfigSerializable
public record SoundData(int intervalTicks, @Nonnull Sound sound, float yaw, float pitch) {
}
