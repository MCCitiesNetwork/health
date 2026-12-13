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

    /** Whole ticks: Health never writes durations, but the superclass needs this. */
    @Override
    protected Object serialize(Duration item, Predicate<Class<?>> typeSupported) {
        return (item.toMillis() / MILLIS_PER_TICK) + "t";
    }
}
