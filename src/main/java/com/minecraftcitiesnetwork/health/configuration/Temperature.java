package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Map;

@ConfigSerializable
public record Temperature(
        @Setting("default") @Required double defaultTemperature,
        @Setting @Required boolean actionbar,
        @Setting @Required Map<String, Double> armor,
        @Setting("biome-offset") @Required Map<String, Double> biomeOffset,
        @Setting("biome-stay") @Required Map<String, BiomeStay> biomeStay,
        @Setting @Required double nether,
        @Setting @Required Environment environment
) {
    public Temperature {
        armor = armor == null ? Map.of() : Map.copyOf(armor);
        biomeOffset = biomeOffset == null ? Map.of() : Map.copyOf(biomeOffset);
        biomeStay = biomeStay == null ? Map.of() : Map.copyOf(biomeStay);
    }
}
