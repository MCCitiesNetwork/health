package com.minecraftcitiesnetwork.health.configuration;

import java.io.IOException;
import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public final class YamlFiles {

    private YamlFiles() {
    }

    @NotNull
    public static ConfigurationNode load(@NotNull Path file, @NotNull TypeSerializerCollection serializers)
            throws IOException {
        // Copying defaults would write each omitted setting back into the node, which Health's serializers cannot do.
        return YamlConfigurationLoader.builder().path(file)
                .defaultOptions(options -> options.serializers(serializers).shouldCopyDefaults(false))
                .build().load();
    }
}
