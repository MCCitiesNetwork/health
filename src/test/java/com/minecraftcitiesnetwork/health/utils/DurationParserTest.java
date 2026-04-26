package com.minecraftcitiesnetwork.health.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class DurationParserTest {

    @Test
    void parsesSimpleUnits() {
        Assertions.assertEquals(Duration.ofSeconds(1), DurationParser.parse("1s"));
        Assertions.assertEquals(Duration.ofMinutes(30), DurationParser.parse("30m"));
        Assertions.assertEquals(Duration.ofHours(2), DurationParser.parse("2h"));
        Assertions.assertEquals(Duration.ofDays(3), DurationParser.parse("3d"));
        Assertions.assertEquals(Duration.ofDays(7), DurationParser.parse("1w"));
    }

    @Test
    void parsesMinecraftTicks() {
        Assertions.assertEquals(Duration.ofMillis(50), DurationParser.parse("1t"));
        Assertions.assertEquals(Duration.ofSeconds(1), DurationParser.parse("20t"));
        Assertions.assertEquals(Duration.ofMillis(1500), DurationParser.parse("1s10t"));
    }

    @Test
    void parsesMultiCharSuffixes() {
        Assertions.assertEquals(Duration.ofMinutes(5), DurationParser.parse("5min"));
        Assertions.assertEquals(Duration.ofHours(3), DurationParser.parse("3hr"));
        Assertions.assertEquals(Duration.ofDays(7), DurationParser.parse("1wk"));
    }

    @Test
    void parsesCompoundDurations() {
        Assertions.assertEquals(Duration.ofHours(27), DurationParser.parse("1d3h"));
        Assertions.assertEquals(
                Duration.ofDays(19).plusHours(12).plusMinutes(30).plusSeconds(10),
                DurationParser.parse("2w5d12h30m10s"));
    }

    @Test
    void parsingIsCaseInsensitive() {
        Assertions.assertEquals(Duration.ofSeconds(1), DurationParser.parse("1S"));
        Assertions.assertEquals(Duration.ofMinutes(30), DurationParser.parse("30M"));
        Assertions.assertEquals(Duration.ofHours(2), DurationParser.parse("2HR"));
    }

    @Test
    void rejectsEmptyAndInvalidStrings() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse(""));
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("abc"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("1y"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("1s "));
    }

    @Test
    void rejectsNonPositiveDurations() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("0s"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("-5s"));
    }

    @Test
    void parseOrFallbackUsesFallbackWhenAbsent() {
        Duration fallback = Duration.ofMinutes(10);
        Assertions.assertEquals(fallback, DurationParser.parseOrFallback(null, fallback));
        Assertions.assertEquals(fallback, DurationParser.parseOrFallback("", fallback));
        Assertions.assertEquals(fallback, DurationParser.parseOrFallback("   ", fallback));
        Assertions.assertEquals(Duration.ofSeconds(5), DurationParser.parseOrFallback("5s", fallback));
    }

    @Test
    void rejectsBareNumbers() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("100"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("0"));
    }

    @Test
    void parseToTicksRoundsToWholeTicks() {
        Assertions.assertEquals(20, DurationParser.parseToTicks("1s"));
        Assertions.assertEquals(1, DurationParser.parseToTicks("1t"));
        Assertions.assertEquals(60, DurationParser.parseToTicks("3s"));
    }
}
