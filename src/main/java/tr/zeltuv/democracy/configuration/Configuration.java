/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package tr.zeltuv.democracy.configuration;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import tr.zeltuv.democracy.DiseasePlugin;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public enum Configuration {
    CONFIGURATION("configuration"),
    CRAFT("craft"),
    DISEASES("diseases"),
    MESSAGES("messages");

    private File file;
    private FileConfiguration config;
    private final String fileName;

    Configuration(String fileName) {
        this.fileName = fileName;
    }

    public FileConfiguration getFileConfiguration() {
        return this.config;
    }

    public void initializeConfiguration(DiseasePlugin plugin) {
        this.file = new File(plugin.getDataFolder(), this.fileName + ".yml");
        if (!this.file.exists()) {
            plugin.saveResource(this.fileName + ".yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(this.file);
        plugin.getLogger().info(this.fileName + ".yml loaded successfully !");
    }

    public void saveConfig() {
        try {
            this.config.save(this.file);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reloadConfig() {
        this.config = YamlConfiguration.loadConfiguration(this.file);
    }

    public String getString(String path) {
        return this.getString(path, false);
    }

    public String getString(String path, boolean replace) {
        String string = this.getFileConfiguration().getString(path);
        if (replace) {
            string = string.replace("&", "§");
        }
        return string;
    }

    public static String getPrefix() {
        return MESSAGES.getString("prefix", true);
    }

    public static String getMessage(String path, boolean prefix) {
        if (prefix) {
            return Configuration.getPrefix() + MESSAGES.getString(path, true);
        }
        return MESSAGES.getString(path, true);
    }

    public static Component message(@Nonnull String path, boolean prefix) {
        String raw;
        if (prefix) {
            raw = getPrefix() + MESSAGES.getString(path, false);
        } else {
            raw = MESSAGES.getString(path, false);
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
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

    public List<Component> messages(String path) {
        List<String> strings = this.getFileConfiguration().getStringList(path);
        return strings.stream()
                .map(LegacyComponentSerializer.legacyAmpersand()::deserialize)
                .map(Component.class::cast)
                .toList();
    }

    public List<String> getStringList(String path, boolean replace) {
        List<String> strings = this.getFileConfiguration().getStringList(path);
        if (replace) {
            strings = new ArrayList<>();
            for (String s : this.getFileConfiguration().getStringList(path)) {
                strings.add(s.replace("&", "§"));
            }
        }
        return strings;
    }
}

