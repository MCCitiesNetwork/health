package com.minecraftcitiesnetwork.health.database.entity;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerTreatmentRow(
        @NotNull UUID playerUuid,
        @NotNull String treatmentId,
        @NotNull String symptomId
) {
}
