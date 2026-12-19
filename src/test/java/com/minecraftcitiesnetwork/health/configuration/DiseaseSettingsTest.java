package com.minecraftcitiesnetwork.health.configuration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class DiseaseSettingsTest {

    private static DiseaseSettings settings(int doseUnits, double displayDivisor) {
        return new DiseaseSettings(Duration.ofSeconds(30), null, Duration.ofMinutes(2), doseUnits, displayDivisor);
    }

    @Test
    void positiveValuesAreUsedAsConfigured() {
        DiseaseSettings settings = settings(3, 25.0D);

        Assertions.assertEquals(3, settings.bloodstreamDoseUnits());
        Assertions.assertEquals(25.0D, settings.bloodTestDisplayDivisor());
    }

    @Test
    void aDoseOrDivisorOfZeroOrLessFallsBackToTheDefault() {
        DiseaseSettings settings = settings(0, -1.0D);

        Assertions.assertEquals(DiseaseSettings.DEFAULT_BLOODSTREAM_DOSE_UNITS, settings.bloodstreamDoseUnits());
        Assertions.assertEquals(DiseaseSettings.DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR,
                settings.bloodTestDisplayDivisor());
    }
}
