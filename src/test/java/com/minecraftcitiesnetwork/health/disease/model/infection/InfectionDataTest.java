package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

class InfectionDataTest {

    @Test
    void defaultsToOneSecondWhenAbsent() {
        InfectionData data = new InfectionData(50.0, List.of());
        Assertions.assertEquals(InfectionData.DEFAULT_CHECK_INTERVAL, data.checkInterval());
        Assertions.assertEquals(Duration.ofSeconds(1), data.checkInterval());
    }

    @Test
    void parsesDurationStringIntervals() {
        InfectionData seconds = new InfectionData(50.0, "10s", List.of());
        Assertions.assertEquals(Duration.ofSeconds(10), seconds.checkInterval());

        InfectionData mixed = new InfectionData(50.0, "1m30s", List.of());
        Assertions.assertEquals(Duration.ofSeconds(90), mixed.checkInterval());

        InfectionData ticks = new InfectionData(50.0, "20t", List.of());
        Assertions.assertEquals(Duration.ofSeconds(1), ticks.checkInterval());
    }

    @Test
    void rejectsBareNumericIntervalsAtAccessorTime() {
        InfectionData bareNumber = new InfectionData(50.0, "30", List.of());
        Assertions.assertThrows(IllegalArgumentException.class, bareNumber::checkInterval);
    }

    @Test
    void rejectsInvalidIntervalsAtAccessorTime() {
        InfectionData bad = new InfectionData(50.0, "bogus", List.of());
        Assertions.assertThrows(IllegalArgumentException.class, bad::checkInterval);
    }

    @Test
    void infectionChanceIsAccessibleAsConfigured() {
        InfectionData data = new InfectionData(7.5, "5s", List.of());
        Assertions.assertEquals(7.5, data.infectionChancePercent());
    }
}
