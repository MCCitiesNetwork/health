package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/** @param amplifier the level the effect shows in game: 1 is level I, and anything lower counts as 1 */
@ConfigSerializable
public record PotionData(
        @Setting @Required @NotNull PotionEffectType potionEffectType,
        @Setting @Required @NotNull Duration duration,
        @Setting @Required int amplifier,
        @Setting boolean particles
) {

    public PotionData {
        amplifier = Math.max(amplifier, 1);
    }
}
