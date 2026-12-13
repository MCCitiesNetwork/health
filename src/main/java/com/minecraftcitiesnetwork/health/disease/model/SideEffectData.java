package com.minecraftcitiesnetwork.health.disease.model;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;

public record SideEffectData(
        @NotNull String symptomId,
        @NotNull Duration duration,
        double chancePercent,
        @NotNull SideEffectCause cause
) {
}
