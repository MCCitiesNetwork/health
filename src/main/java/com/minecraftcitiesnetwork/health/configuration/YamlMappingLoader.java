package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * YAML → Configurate object-mapped types via {@link ConfigurationNode#get(Class)}. {@link ConfigurationNode} stays in this class.
 */
public final class YamlMappingLoader {

    private YamlMappingLoader() {
    }

    @Nonnull
    public static PluginRootConfig loadPluginRoot(@Nonnull Path yamlFile) throws ConfigurateException {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .path(yamlFile)
                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                .build();
        ConfigurationNode root = loader.load();
        return Objects.requireNonNull(root.get(PluginRootConfig.class), "configuration.yml root");
    }

    public static <D> D loadModelData(
            @Nonnull Path yamlFile,
            @Nonnull Class<D> dataClass,
            @Nonnull TypeSerializerCollection serializers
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
