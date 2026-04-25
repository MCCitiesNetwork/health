package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

/**
 * Root mapping for {@code configuration.yml}, loaded via Configurate object mapping.
 */
@ConfigSerializable
public record PluginRootConfig(
        @Setting @Required Scope scope,
        @Setting @Required Placeholders placeholders,
        @Setting @Required Temperature temperature,
        @Setting @Required DiseaseSettings disease
) {
}
