package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import javax.annotation.Nonnull;
import java.time.Duration;

@ConfigSerializable
public record PotionData(
        @Setting @Required @Nonnull PotionEffectType potionEffectType,
        @Setting("duration") @Required @Nonnull String durationRaw,
        @Setting @Required int amplifier,
        @Setting boolean particles
) {

    @Nonnull
    public Duration duration() {
        return DurationParser.parse(this.durationRaw);
    }
}
