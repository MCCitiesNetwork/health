package com.minecraftcitiesnetwork.health.configuration;

import org.bukkit.plugin.Plugin;
import org.spongepowered.configurate.ConfigurateException;
import org.jetbrains.annotations.NotNull;

import java.io.File;

/**
 * Loads {@code configuration.yml} into {@link PluginRootConfig} (Configurate {@code @ConfigSerializable} records).
 */
public final class PluginConfiguration {

    private static final String FILE_STEM = "configuration";

    private File file;
    private volatile PluginRootConfig root;

    @NotNull
    public PluginRootConfig root() {
        return this.root;
    }

    public void initialize(Plugin plugin) {
        this.file = new File(plugin.getDataFolder(), FILE_STEM + ".yml");
        if (!this.file.exists()) {
            plugin.saveResource(FILE_STEM + ".yml", false);
        }
        try {
            apply(read());
        } catch (ConfigurateException e) {
            throw new IllegalStateException("Failed to load " + FILE_STEM + ".yml", e);
        }
        plugin.getLogger().info(FILE_STEM + ".yml loaded successfully !");
    }

    /** Reads the file without putting it into effect. Safe off the main thread. */
    @NotNull
    public PluginRootConfig read() throws ConfigurateException {
        return YamlMappingLoader.loadPluginRoot(this.file.toPath());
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
