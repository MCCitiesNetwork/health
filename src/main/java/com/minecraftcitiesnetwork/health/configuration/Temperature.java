package com.minecraftcitiesnetwork.health.configuration;

import org.bukkit.inventory.EquipmentSlot;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@ConfigSerializable
public record Temperature(
        @Setting("default") @Required double defaultTemperature,
        @Setting("cold-below") @Required double coldBelow,
        @Setting("hot-above") @Required double hotAbove,
        @Setting @Required Map<EquipmentSlot, Double> armor,
        @Setting("biome-offset") @Required Map<String, Double> biomeOffset,
        @Setting("biome-stay") @Required Map<String, BiomeStay> biomeStay,
        @Setting @Required double nether,
        @Setting @Required Environment environment
) {

    public Temperature {
        armor = Map.copyOf(armor);
        biomeOffset = Map.copyOf(biomeOffset);
        biomeStay = Map.copyOf(biomeStay);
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
