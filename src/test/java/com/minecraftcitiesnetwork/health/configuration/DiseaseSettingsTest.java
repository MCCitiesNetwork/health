package com.minecraftcitiesnetwork.health.configuration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class DiseaseSettingsTest {

    @Test
    void defaultsApplyWhenAllFieldsAbsent() {
        DiseaseSettings settings = new DiseaseSettings(null, null, null, null, null);
        Assertions.assertEquals(DiseaseSettings.DEFAULT_WASH_BASIN_EFFECTIVE, settings.washBasinEffective());
        Assertions.assertEquals(DiseaseSettings.DEFAULT_BLOODSTREAM_REDUCTION_INTERVAL,
                settings.bloodstreamReductionInterval());
        Assertions.assertEquals(DiseaseSettings.DEFAULT_BLOODSTREAM_DOSE_UNITS, settings.bloodstreamDoseUnits());
        Assertions.assertEquals(DiseaseSettings.DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR,
                settings.bloodTestDisplayDivisor());
    }

    @Test
    void providedDurationsOverrideDefaults() {
        DiseaseSettings settings = new DiseaseSettings(
                Duration.ofSeconds(45), null, Duration.ofMinutes(5), null, null);
        Assertions.assertEquals(Duration.ofSeconds(45), settings.washBasinEffective());
        Assertions.assertEquals(Duration.ofMinutes(5), settings.bloodstreamReductionInterval());
    }
}
