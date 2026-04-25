package com.minecraftcitiesnetwork.health.database.entity;

import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.UUID;

public record VaccinationRecordRow(
        @NotNull UUID playerUuid,
        @NotNull String vaccineId,
        @NotNull Instant vaccineExpiryDate
) {
}
