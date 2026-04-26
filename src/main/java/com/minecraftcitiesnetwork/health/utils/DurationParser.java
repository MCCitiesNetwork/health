package com.minecraftcitiesnetwork.health.utils;

import io.papermc.paper.util.Tick;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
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

    private static final long MILLIS_PER_TICK = 50L;
    private static final long MILLIS_PER_SECOND = 1_000L;
    private static final long MILLIS_PER_MINUTE = 60L * MILLIS_PER_SECOND;
    private static final long MILLIS_PER_HOUR = 60L * MILLIS_PER_MINUTE;
    private static final long MILLIS_PER_DAY = 24L * MILLIS_PER_HOUR;
    private static final long MILLIS_PER_WEEK = 7L * MILLIS_PER_DAY;

    /**
     * Ordered map of unit suffix → multiplier in milliseconds, longest suffix first so greedy
     * regex matching prefers multi-char suffixes (e.g. {@code min}) over single-char ones (e.g.
     * {@code m}).
     */
    private static final Map<String, Long> UNIT_TO_MILLIS;

    static {
        UNIT_TO_MILLIS = new LinkedHashMap<>();
        UNIT_TO_MILLIS.put("min", MILLIS_PER_MINUTE);
        UNIT_TO_MILLIS.put("wk", MILLIS_PER_WEEK);
        UNIT_TO_MILLIS.put("hr", MILLIS_PER_HOUR);
        UNIT_TO_MILLIS.put("w", MILLIS_PER_WEEK);
        UNIT_TO_MILLIS.put("d", MILLIS_PER_DAY);
        UNIT_TO_MILLIS.put("h", MILLIS_PER_HOUR);
        UNIT_TO_MILLIS.put("m", MILLIS_PER_MINUTE);
        UNIT_TO_MILLIS.put("s", MILLIS_PER_SECOND);
        UNIT_TO_MILLIS.put("t", MILLIS_PER_TICK);
    }

    private static final Pattern FULL_PATTERN;
    private static final Pattern SEGMENT_PATTERN;

    static {
        String unitGroup = String.join("|", UNIT_TO_MILLIS.keySet());
        SEGMENT_PATTERN = Pattern.compile("(\\d+)(" + unitGroup + ")", Pattern.CASE_INSENSITIVE);
        FULL_PATTERN = Pattern.compile("^(?:" + SEGMENT_PATTERN.pattern() + ")+$", Pattern.CASE_INSENSITIVE);
    }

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
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Duration string must not be empty");
        }

        String normalized = input.toLowerCase();

        if (!FULL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid duration format: '" + input + "'");
        }

        long totalMillis = 0;
        Matcher matcher = SEGMENT_PATTERN.matcher(normalized);

        while (matcher.find()) {
            long amount = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            Long multiplier = UNIT_TO_MILLIS.get(unit);
            // Multiplier is non-null because FULL_PATTERN already validated the input.
            totalMillis += amount * multiplier;
        }

        if (totalMillis <= 0) {
            throw new IllegalArgumentException("Duration must be positive: '" + input + "'");
        }

        return Duration.ofMillis(totalMillis);
    }

    /**
     * Parse {@code input} when present (non-null and non-blank), otherwise return {@code fallback}.
     */
    public static @NotNull Duration parseOrFallback(@Nullable String input, @NotNull Duration fallback) {
        if (input == null || input.isBlank()) {
            return fallback;
        }
        return parse(input.trim());
    }

    /**
     * Convenience wrapper that returns the parsed duration in whole seconds.
     */
    public static long parseToSeconds(@NotNull String input) {
        return parse(input).getSeconds();
    }

    /**
     * Convenience wrapper that returns the parsed duration in Minecraft ticks (20 ticks per
     * second). Sub-tick precision is rounded down via {@link Tick#fromDuration(Duration)}.
     */
    public static int parseToTicks(@NotNull String input) {
        return Tick.tick().fromDuration(parse(input));
    }
}
