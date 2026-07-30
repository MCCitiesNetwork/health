package com.minecraftcitiesnetwork.health.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class UtilsTest {

    @Test
    void formatsWholeUnits() {
        Assertions.assertEquals("1 Day", Utils.formatDuration(DurationParser.parse("1d")));
        Assertions.assertEquals("30 Minutes", Utils.formatDuration(DurationParser.parse("30m")));
        Assertions.assertEquals("7 Days", Utils.formatDuration(DurationParser.parse("1w")));
        Assertions.assertEquals("1 Second", Utils.formatDuration(DurationParser.parse("1s")));
    }

    @Test
    void formatsCompoundDurationsAndSkipsZeroUnits() {
        Assertions.assertEquals("1 Day 2 Hours 3 Minutes 4 Seconds",
                Utils.formatDuration(DurationParser.parse("1d2h3m4s")));
        Assertions.assertEquals("1 Day 4 Seconds", Utils.formatDuration(DurationParser.parse("1d4s")));
        Assertions.assertEquals("2 Hours 30 Minutes", Utils.formatDuration(DurationParser.parse("2h30m")));
    }

    @Test
    void formatsSubSecondAndZeroDurations() {
        Assertions.assertEquals("500 Milliseconds", Utils.formatDuration(DurationParser.parse("10t")));
        Assertions.assertEquals("0 Seconds", Utils.formatDuration(Duration.ZERO));
        Assertions.assertEquals("0 Seconds", Utils.formatDuration(Duration.ofSeconds(-5)));
    }
}
