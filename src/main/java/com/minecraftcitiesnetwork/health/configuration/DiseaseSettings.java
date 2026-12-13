package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

@ConfigSerializable
public record DiseaseSettings(
        @Setting("wash-basin-effective") @Nullable Duration washBasinEffectiveSetting,
        @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId,
        @Setting("bloodstream-reduction-interval") @Nullable Duration bloodstreamReductionIntervalSetting,
        @Setting("bloodstream-dose-units") @Nullable Integer bloodstreamDoseUnitsRaw,
        @Setting("blood-test-display-divisor") @Nullable Double bloodTestDisplayDivisorRaw
) {

    /** Default duration the wash basin remains effective when the option is absent from config. */
    public static final Duration DEFAULT_WASH_BASIN_EFFECTIVE = Duration.ofSeconds(30);

    /** Default duration between bloodstream decay ticks when the option is absent from config. */
    public static final Duration DEFAULT_BLOODSTREAM_REDUCTION_INTERVAL = Duration.ofSeconds(120);

    /** Default dose set in the bloodstream each time a treatment is consumed. */
    public static final int DEFAULT_BLOODSTREAM_DOSE_UNITS = 10;

    /** Default divisor applied when displaying bloodstream readings in blood tests. */
    public static final double DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR = 50.0D;

    public Duration washBasinEffective() {
        return this.washBasinEffectiveSetting == null
                ? DEFAULT_WASH_BASIN_EFFECTIVE
                : this.washBasinEffectiveSetting;
    }

    public Duration bloodstreamReductionInterval() {
        return this.bloodstreamReductionIntervalSetting == null
                ? DEFAULT_BLOODSTREAM_REDUCTION_INTERVAL
                : this.bloodstreamReductionIntervalSetting;
    }

    public int bloodstreamDoseUnits() {
        if (this.bloodstreamDoseUnitsRaw == null || this.bloodstreamDoseUnitsRaw <= 0) {
            return DEFAULT_BLOODSTREAM_DOSE_UNITS;
        }
        return this.bloodstreamDoseUnitsRaw;
    }

    public double bloodTestDisplayDivisor() {
        if (this.bloodTestDisplayDivisorRaw == null || this.bloodTestDisplayDivisorRaw <= 0) {
            return DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR;
        }
        return this.bloodTestDisplayDivisorRaw;
    }
}
