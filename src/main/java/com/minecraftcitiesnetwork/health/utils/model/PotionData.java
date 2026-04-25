package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;

@ConfigSerializable
public record PotionData(

        @Setting @Required @Nonnull PotionEffectType potionEffectType,
        @Setting @Required int durationSeconds,
        @Setting @Required int amplifier,
        @Setting boolean particles
) {
}
