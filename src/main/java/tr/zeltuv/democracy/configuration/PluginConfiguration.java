package tr.zeltuv.democracy.configuration;

import org.bukkit.plugin.Plugin;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import javax.annotation.Nonnull;
import java.io.File;
import java.nio.file.Path;

/**
 * Loads {@code configuration.yml} via Configurate into {@link PluginRootConfig}.
 */
public final class PluginConfiguration {

    private static final String FILE_STEM = "configuration";

    private File file;
    private PluginRootConfig root;

    @Nonnull
    public PluginRootConfig root() {
        return this.root;
    }

    public void initialize(Plugin plugin) {
        this.file = new File(plugin.getDataFolder(), FILE_STEM + ".yml");
        if (!this.file.exists()) {
            plugin.saveResource(FILE_STEM + ".yml", false);
        }
        reload();
        plugin.getLogger().info(FILE_STEM + ".yml loaded successfully !");
    }

    public void reload() {
        Path path = this.file.toPath();
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder().path(path).build();
        try {
            ConfigurationNode node = loader.load();
            ObjectMapper<PluginRootConfig> mapper =
                    ObjectMapper.factory().get(PluginRootConfig.class);
            this.root = mapper.load(node);
        } catch (ConfigurateException e) {
            throw new IllegalStateException("Failed to load " + FILE_STEM + ".yml", e);
        }
    }

    @Nonnull
    public String coloredPlaceholderNone() {
        String raw = this.root.placeholders().none();
        if (raw == null) {
            return "";
        }
        return raw.replace('&', '§');
    }
}
