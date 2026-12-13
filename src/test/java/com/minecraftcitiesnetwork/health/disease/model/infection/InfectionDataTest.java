package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

class InfectionDataTest {

    @Test
    void theCheckIntervalDefaultsToOneSecond() {
        Assertions.assertEquals(Duration.ofSeconds(1), new InfectionData(50.0, null, List.of()).checkInterval());
        Assertions.assertEquals(Duration.ofSeconds(90),
                new InfectionData(50.0, Duration.ofSeconds(90), List.of()).checkInterval());
    }
}
