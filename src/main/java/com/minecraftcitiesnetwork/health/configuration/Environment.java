package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record Environment(
        @Setting @Required Lava lava,
        @Setting @Required OutHouseEffect night,
        @Setting @Required OutHouseEffect rain,
        @Setting @Required Campfire campfire
) {
}
