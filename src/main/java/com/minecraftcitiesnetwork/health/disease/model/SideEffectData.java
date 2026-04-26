package com.minecraftcitiesnetwork.health.disease.model;

import javax.annotation.Nonnull;
import java.time.Duration;

public record SideEffectData(
        @Nonnull String symptomId,
        @Nonnull Duration duration,
        double chancePercent,
        @Nonnull SideEffectCause cause
) {
}
