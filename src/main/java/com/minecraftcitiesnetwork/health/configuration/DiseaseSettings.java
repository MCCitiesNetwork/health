package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nullable;

@ConfigSerializable
public record DiseaseSettings(
        @Setting("wash-basin-effective-seconds") @Required int washBasinEffectiveSeconds,
        @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId,
        @Setting("bloodstream-reduction-interval-seconds") @Nullable Integer bloodstreamReductionIntervalSecondsRaw,
        @Setting("bloodstream-dose-units") @Nullable Integer bloodstreamDoseUnitsRaw,
        @Setting("blood-test-display-divisor") @Nullable Double bloodTestDisplayDivisorRaw
) {

    /** Default seconds between decay ticks when the option is absent from config. */
    public static final int DEFAULT_BLOODSTREAM_REDUCTION_INTERVAL_SECONDS = 120;

    /** Default dose set in the bloodstream each time a treatment is consumed. */
    public static final int DEFAULT_BLOODSTREAM_DOSE_UNITS = 10;

    /** Default divisor applied when displaying bloodstream readings in blood tests. */
    public static final double DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR = 50.0D;

    public int bloodstreamReductionIntervalSeconds() {
        if (this.bloodstreamReductionIntervalSecondsRaw == null || this.bloodstreamReductionIntervalSecondsRaw <= 0) {
            return DEFAULT_BLOODSTREAM_REDUCTION_INTERVAL_SECONDS;
        }
        return this.bloodstreamReductionIntervalSecondsRaw;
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
