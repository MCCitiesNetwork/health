package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;

/**
 * YAML → Configurate object-mapped types via {@link ConfigurationNode#get(Class)}. {@link ConfigurationNode} stays in this class.
 */
public final class YamlMappingLoader {

    private YamlMappingLoader() {
    }

    @NotNull
    public static <D> D load(
            @NotNull Path yamlFile,
            @NotNull Class<D> dataClass,
            @NotNull TypeSerializerCollection serializers
    ) throws IOException {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .path(yamlFile)
                .defaultOptions(options -> options.serializers(serializers))
                .build();
        ConfigurationNode root = loader.load();
        D value = root.get(dataClass);
        if (value == null) {
            throw new IOException("Failed to deserialize " + dataClass.getName() + " from " + yamlFile);
        }
        return value;
    }
}
