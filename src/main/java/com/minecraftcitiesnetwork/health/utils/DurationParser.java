package com.minecraftcitiesnetwork.health.utils;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Plugin-wide duration parsing for human-readable strings such as {@code 1s}, {@code 30m},
 * {@code 2h}, {@code 1d3hr}, {@code 1s10t}, or compound strings like {@code 2w5d12h30m10s}.
 *
 * <p>Supported time units (case-insensitive):</p>
 * <ul>
 *   <li>{@code t} - Minecraft ticks (50ms)</li>
 *   <li>{@code s} - seconds</li>
 *   <li>{@code m}, {@code min} - minutes</li>
 *   <li>{@code h}, {@code hr} - hours</li>
 *   <li>{@code d} - days</li>
 *   <li>{@code w}, {@code wk} - weeks</li>
 * </ul>
 *
 * <p>Inputs must always include a unit suffix; bare numeric values are rejected.</p>
 */
public final class DurationParser {

    private static final Map<String, Duration> UNITS = Map.of(
            "t", Duration.ofMillis(50),
            "s", Duration.ofSeconds(1),
            "m", Duration.ofMinutes(1), "min", Duration.ofMinutes(1),
            "h", Duration.ofHours(1), "hr", Duration.ofHours(1),
            "d", Duration.ofDays(1),
            "w", Duration.ofDays(7), "wk", Duration.ofDays(7));

    private static final Pattern SEGMENT = Pattern.compile("(\\d+)(min|wk|hr|[wdhmst])");
    private static final Pattern WHOLE = Pattern.compile("(?:" + SEGMENT.pattern() + ")+");

    private DurationParser() {
        throw new AssertionError("Utility class");
    }

    /**
     * Parse a human-readable duration string into a {@link Duration}.
     *
     * @param input the duration string (e.g. {@code "1d3hr"}, {@code "30m"}, {@code "20t"})
     * @return the parsed {@link Duration}
     * @throws IllegalArgumentException if the input is empty or contains invalid segments
     */
    public static @NotNull Duration parse(@NotNull String input) {
        String normalized = input.toLowerCase(Locale.ROOT);
        if (!WHOLE.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid duration format: '" + input + "'");
        }
        long totalMillis = SEGMENT.matcher(normalized).results()
                .mapToLong(segment -> Long.parseLong(segment.group(1)) * UNITS.get(segment.group(2)).toMillis())
                .sum();
        if (totalMillis <= 0) {
            throw new IllegalArgumentException("Duration must be positive: '" + input + "'");
        }
        return Duration.ofMillis(totalMillis);
    }
}
