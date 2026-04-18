package tr.zeltuv.democracy.configuration;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and exposes {@code configuration.yml} for the plugin instance.
 */
public final class PluginConfiguration {

    private static final String FILE_STEM = "configuration";

    private File file;
    private FileConfiguration config;

    public FileConfiguration getFileConfiguration() {
        return this.config;
    }

    public void initialize(Plugin plugin) {
        this.file = new File(plugin.getDataFolder(), FILE_STEM + ".yml");
        if (!this.file.exists()) {
            plugin.saveResource(FILE_STEM + ".yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(this.file);
        plugin.getLogger().info(FILE_STEM + ".yml loaded successfully !");
    }

    public void save() {
        try {
            this.config.save(this.file);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reload() {
        this.config = YamlConfiguration.loadConfiguration(this.file);
    }

    public String getString(String path) {
        return this.getString(path, false);
    }

    public String getString(String path, boolean replaceAmpersandColor) {
        String string = this.getFileConfiguration().getString(path);
        if (replaceAmpersandColor && string != null) {
            string = string.replace("&", "§");
        }
        return string;
    }

    public int getInt(String path) {
        return this.getFileConfiguration().getInt(path);
    }

    public double getDouble(String path) {
        return this.getFileConfiguration().getDouble(path);
    }

    public boolean getBoolean(String path) {
        return this.getFileConfiguration().getBoolean(path);
    }

    public List<String> getStringList(String path, boolean replaceAmpersandColor) {
        List<String> strings = this.getFileConfiguration().getStringList(path);
        if (replaceAmpersandColor) {
            strings = new ArrayList<>();
            for (String s : this.getFileConfiguration().getStringList(path)) {
                strings.add(s.replace("&", "§"));
            }
        }
        return strings;
    }
}
