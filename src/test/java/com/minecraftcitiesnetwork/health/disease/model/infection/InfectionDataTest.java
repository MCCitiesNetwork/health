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
    void usesProvidedCheckInterval() {
        InfectionData seconds = new InfectionData(50.0, Duration.ofSeconds(10), List.of());
        Assertions.assertEquals(Duration.ofSeconds(10), seconds.checkInterval());

        InfectionData mixed = new InfectionData(50.0, Duration.ofSeconds(90), List.of());
        Assertions.assertEquals(Duration.ofSeconds(90), mixed.checkInterval());

        InfectionData ticks = new InfectionData(50.0, Duration.ofMillis(1000), List.of());
        Assertions.assertEquals(Duration.ofSeconds(1), ticks.checkInterval());
    }

    @Test
    void infectionChanceIsAccessibleAsConfigured() {
        InfectionData data = new InfectionData(7.5, Duration.ofSeconds(5), List.of());
        Assertions.assertEquals(7.5, data.infectionChancePercent());
    }
}
