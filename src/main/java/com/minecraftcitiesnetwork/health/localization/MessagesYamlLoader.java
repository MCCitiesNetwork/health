package com.minecraftcitiesnetwork.health.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads {@code messages.yml} into {@link MessageDefinitions}. Configurate node handling stays in this class only.
 */
public final class MessagesYamlLoader {

    /**
     * The prefix is prepended by the sending code, so a {@code <prefix>} written into a message —
     * as every pre-4.1 {@code messages.yml} does — resolves to nothing and is dropped here rather
     * than rendering as literal text.
     */
    private static final String LEGACY_PREFIX_TAG = "<prefix>";

    private MessagesYamlLoader() {
    }

    /**
     * Loads {@code yamlFile} on top of {@code bundledDefaults}, so keys absent from the former take
     * their value from the latter.
     *
     * @param bundledDefaults may be {@code null}, in which case only {@code yamlFile} is read
     */
    public static MessageDefinitions load(@NotNull Path yamlFile, @Nullable InputStream bundledDefaults)
            throws IOException {
        Map<String, String> raw = new HashMap<>();
        if (bundledDefaults != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(bundledDefaults, StandardCharsets.UTF_8))) {
                collect(YamlConfigurationLoader.builder().source(() -> reader), "bundled messages.yml", raw);
            }
        }
        collect(YamlConfigurationLoader.builder().path(yamlFile), yamlFile.toString(), raw);
        Map<String, Component> components = new HashMap<>(raw.size());
        raw.forEach((key, value) -> components.put(key, MiniMessage.miniMessage().deserialize(value)));
        return new MessageDefinitions(Map.copyOf(components), Map.copyOf(raw));
    }

    private static void collect(
            @NotNull YamlConfigurationLoader.Builder builder,
            @NotNull String source,
            @NotNull Map<String, String> raw
    ) throws IOException {
        try {
            loadInto("", builder.nodeStyle(NodeStyle.BLOCK).build().load(), raw);
        } catch (ConfigurateException e) {
            throw new IOException("Failed to load messages from " + source, e);
        }
    }

    private static void loadInto(String path, ConfigurationNode root, Map<String, String> raw) {
        if (!root.isMap() && !root.isList()) {
            // Configurate reports a node holding the empty string as empty(), so scalars are
            // detected via rawScalar to keep keys deliberately set to "".
            Object scalar = root.rawScalar();
            if (scalar != null) {
                raw.put(path, String.valueOf(scalar).trim().replace(LEGACY_PREFIX_TAG, "").trim());
            }
        }
        for (Map.Entry<Object, ? extends ConfigurationNode> entry : root.childrenMap().entrySet()) {
            String newPath = path.isEmpty() ? entry.getKey().toString() : path + "." + entry.getKey();
            loadInto(newPath, entry.getValue(), raw);
        }
    }
}
