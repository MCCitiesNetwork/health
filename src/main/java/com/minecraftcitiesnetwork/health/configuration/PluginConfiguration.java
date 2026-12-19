package com.minecraftcitiesnetwork.health.configuration;

import org.jetbrains.annotations.NotNull;

import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import java.io.IOException;
import java.util.Set;

/**
 * Loads {@code configuration.yml} into {@link PluginRootConfig} (Configurate {@code @ConfigSerializable} records).
 */
public final class PluginConfiguration {

    /** Maps whose entries the operator chooses, so one they removed is not a missing setting. */
    static final Set<String> OPERATOR_DEFINED = Set.of(
            "scope.disabled-regions",
            "temperature.armor",
            "temperature.biome-offset",
            "temperature.biome-stay");

    private static final String FILE_NAME = "configuration.yml";

    private final BundledFiles files;
    private volatile PluginRootConfig root;

    public PluginConfiguration(@NotNull BundledFiles files) {
        this.files = files;
    }

    @NotNull
    public PluginRootConfig root() {
        return this.root;
    }

    /** Reads the file without putting it into effect. Safe off the main thread. */
    @NotNull
    public PluginRootConfig read() throws IOException {
        return this.files.read(FILE_NAME, OPERATOR_DEFINED, Serializers.createDefaults())
                .require(PluginRootConfig.class);
    }

    public void apply(@NotNull PluginRootConfig loaded) {
        this.root = loaded;
    }

    @NotNull
    public String coloredPlaceholderNone() {
        return this.root.placeholders().none().replace('&', '§');
    }
}
