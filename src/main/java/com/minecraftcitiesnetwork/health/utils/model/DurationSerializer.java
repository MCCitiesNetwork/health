package com.minecraftcitiesnetwork.health.utils.model;

import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import java.lang.reflect.Type;
import java.time.Duration;
import java.util.function.Predicate;

/**
 * Configurate {@link ScalarSerializer} for {@link Duration} values, backed by
 * {@link DurationParser}. Reads human-readable duration strings such as {@code "1s"},
 * {@code "30m"}, {@code "2h"}, {@code "20t"}, and compounds like {@code "1d3hr"}.
 */
public class DurationSerializer extends ScalarSerializer<Duration> {

    private static final long MILLIS_PER_TICK = 50L;
    private static final long MILLIS_PER_SECOND = 1_000L;
    private static final long MILLIS_PER_MINUTE = 60L * MILLIS_PER_SECOND;
    private static final long MILLIS_PER_HOUR = 60L * MILLIS_PER_MINUTE;
    private static final long MILLIS_PER_DAY = 24L * MILLIS_PER_HOUR;

    public DurationSerializer() {
        super(Duration.class);
    }

    @Override
    public Duration deserialize(Type type, Object obj) throws SerializationException {
        if (obj == null) {
            return null;
        }
        if (!(obj instanceof String string)) {
            throw new SerializationException(
                    "Unsupported duration value! Expected a duration string like '1s' or '20t', got: "
                            + obj.getClass().getName());
        }
        String trimmed = string.trim();
        if (trimmed.isEmpty()) {
            throw new SerializationException("Duration string is empty");
        }
        try {
            return DurationParser.parse(trimmed);
        } catch (IllegalArgumentException ex) {
            SerializationException wrapped = new SerializationException(
                    "Invalid duration: '" + string + "'");
            wrapped.initCause(ex);
            throw wrapped;
        }
    }

    /**
     * Writes the duration back as a duration string using the largest cleanly-divisible unit
     * (days, hours, minutes, seconds, or Minecraft ticks).
     */
    @Override
    protected Object serialize(Duration item, Predicate<Class<?>> typeSupported) {
        long millis = item.toMillis();
        if (millis <= 0) {
            return "0s";
        }
        if (millis % MILLIS_PER_DAY == 0) {
            return (millis / MILLIS_PER_DAY) + "d";
        }
        if (millis % MILLIS_PER_HOUR == 0) {
            return (millis / MILLIS_PER_HOUR) + "h";
        }
        if (millis % MILLIS_PER_MINUTE == 0) {
            return (millis / MILLIS_PER_MINUTE) + "m";
        }
        if (millis % MILLIS_PER_SECOND == 0) {
            return (millis / MILLIS_PER_SECOND) + "s";
        }
        if (millis % MILLIS_PER_TICK == 0) {
            return (millis / MILLIS_PER_TICK) + "t";
        }
        return (millis / MILLIS_PER_TICK) + "t";
    }
}
