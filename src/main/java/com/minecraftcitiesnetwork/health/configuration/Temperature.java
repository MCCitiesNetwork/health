package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@ConfigSerializable
public record Temperature(
        @Setting("default") @Required double defaultTemperature,
        @Setting("cold-below") Double coldBelow,
        @Setting("hot-above") Double hotAbove,
        @Setting @Required Map<String, Double> armor,
        @Setting("biome-offset") @Required Map<String, Double> biomeOffset,
        @Setting("biome-stay") @Required Map<String, BiomeStay> biomeStay,
        @Setting @Required double nether,
        @Setting @Required Environment environment
) {

    /** Readouts strictly below this render as cold when the option is absent from config. */
    public static final double DEFAULT_COLD_BELOW = 10.0D;

    /** Readouts strictly above this render as hot when the option is absent from config. */
    public static final double DEFAULT_HOT_ABOVE = 30.0D;

    public Temperature {
        armor = armor == null ? Map.of() : Map.copyOf(armor);
        biomeOffset = biomeOffset == null ? Map.of() : Map.copyOf(biomeOffset);
        biomeStay = biomeStay == null ? Map.of() : Map.copyOf(biomeStay);
        coldBelow = coldBelow == null ? DEFAULT_COLD_BELOW : coldBelow;
        hotAbove = hotAbove == null ? DEFAULT_HOT_ABOVE : hotAbove;
    }

    /** Which band {@code temperature} falls in. Overlapping thresholds resolve as cold. */
    @NotNull
    public Band bandFor(double temperature) {
        if (temperature < this.coldBelow) {
            return Band.COLD;
        }
        if (temperature > this.hotAbove) {
            return Band.HOT;
        }
        return Band.NORMAL;
    }

    public enum Band {
        COLD,
        NORMAL,
        HOT
    }
}
