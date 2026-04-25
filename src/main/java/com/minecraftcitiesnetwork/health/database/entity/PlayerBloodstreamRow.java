package com.minecraftcitiesnetwork.health.database.entity;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerBloodstreamRow(
        @NotNull UUID playerUuid,
        @NotNull String treatmentId,
        int internalAmount
) {
}
