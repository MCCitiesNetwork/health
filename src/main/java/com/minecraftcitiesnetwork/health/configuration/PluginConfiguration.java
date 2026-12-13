package com.minecraftcitiesnetwork.health.configuration;

import org.bukkit.plugin.Plugin;
import org.spongepowered.configurate.ConfigurateException;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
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

    private Path file;
    private volatile PluginRootConfig root;

    @NotNull
    public PluginRootConfig root() {
        return this.root;
    }

    public void initialize(Plugin plugin) {
        BundledFiles files = new BundledFiles(plugin.getDataFolder().toPath(), plugin.getLogger());
        try {
            this.file = files.install(FILE_NAME);
            apply(read());
            files.warnAboutMissingKeys(FILE_NAME, OPERATOR_DEFINED);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + FILE_NAME, ex);
        }
        plugin.getLogger().info(FILE_NAME + " loaded successfully !");
    }

    /** Reads the file without putting it into effect. Safe off the main thread. */
    @NotNull
    public PluginRootConfig read() throws ConfigurateException {
        return YamlMappingLoader.loadPluginRoot(this.file);
    }

    public void apply(@NotNull PluginRootConfig loaded) {
        this.root = loaded;
    }

    @NotNull
    public String coloredPlaceholderNone() {
        String raw = this.root.placeholders().none();
        if (raw == null) {
            return "";
        }
        return raw.replace('&', '§');
    }
}
