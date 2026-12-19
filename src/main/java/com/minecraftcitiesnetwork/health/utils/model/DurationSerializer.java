package com.minecraftcitiesnetwork.health.utils.model;

import com.minecraftcitiesnetwork.health.utils.DurationParser;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.time.Duration;

/**
 * Reads human-readable durations such as {@code "1s"}, {@code "30m"}, {@code "20t"} and {@code "1d3hr"}
 * through {@link DurationParser}, so every one is at least a tick long.
 */
public class DurationSerializer extends ReadOnlySerializer<Duration> {

    @Override
    public Duration deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String duration = node.getString();
        if (duration == null) {
            return null;
        }
        try {
            return DurationParser.parse(duration.trim());
        } catch (IllegalArgumentException ex) {
            throw new SerializationException(node, type,
                    "Invalid duration '" + duration + "'. Use one like '1s' or '20t'.", ex);
        }
    }
}
