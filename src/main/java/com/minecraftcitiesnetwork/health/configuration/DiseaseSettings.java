package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

@ConfigSerializable
public record DiseaseSettings(
        @Setting("wash-basin-effective") @Required @NotNull Duration washBasinEffective,
        @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId,
        @Setting("bloodstream-reduction-interval") @Required @NotNull Duration bloodstreamReductionInterval,
        @Setting("bloodstream-dose-units") @Required int bloodstreamDoseUnits,
        @Setting("blood-test-display-divisor") @Required double bloodTestDisplayDivisor
) {

    /** Used in place of a dose that is zero or negative. */
    public static final int DEFAULT_BLOODSTREAM_DOSE_UNITS = 10;

    /** Used in place of a divisor that is zero or negative. */
    public static final double DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR = 50.0D;

    public DiseaseSettings {
        bloodstreamDoseUnits = bloodstreamDoseUnits > 0 ? bloodstreamDoseUnits : DEFAULT_BLOODSTREAM_DOSE_UNITS;
        bloodTestDisplayDivisor = bloodTestDisplayDivisor > 0
                ? bloodTestDisplayDivisor
                : DEFAULT_BLOOD_TEST_DISPLAY_DIVISOR;
    }
}
