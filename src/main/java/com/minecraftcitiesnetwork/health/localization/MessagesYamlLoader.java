package com.minecraftcitiesnetwork.health.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.spongepowered.configurate.ConfigurationNode;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Turns {@code messages.yml} into {@link MessageDefinitions}.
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

    @NotNull
    public static MessageDefinitions load(@NotNull ConfigurationNode messages) {
        Map<String, String> raw = new HashMap<>();
        loadInto("", messages, raw);
        Map<String, Component> components = new HashMap<>(raw.size());
        raw.forEach((key, value) -> components.put(key, MiniMessage.miniMessage().deserialize(value)));
        return new MessageDefinitions(Map.copyOf(components), Map.copyOf(raw));
    }

    private static void loadInto(String path, ConfigurationNode root, Map<String, String> raw) {
        // Configurate reports a node holding the empty string as empty(), so scalars are
        // detected via rawScalar to keep keys deliberately set to "".
        Object scalar = root.rawScalar();
        if (scalar != null) {
            raw.put(path, String.valueOf(scalar).replace(LEGACY_PREFIX_TAG, "").trim());
        }
        for (Map.Entry<Object, ? extends ConfigurationNode> entry : root.childrenMap().entrySet()) {
            String newPath = path.isEmpty() ? entry.getKey().toString() : path + "." + entry.getKey();
            loadInto(newPath, entry.getValue(), raw);
        }
    }
}
