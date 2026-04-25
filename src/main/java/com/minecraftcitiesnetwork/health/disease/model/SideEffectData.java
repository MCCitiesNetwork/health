package com.minecraftcitiesnetwork.health.disease.model;

import javax.annotation.Nonnull;

public record SideEffectData(
        @Nonnull String symptomId,
        int duration,
        double chancePercent,
        @Nonnull SideEffectCause cause
) {

}
