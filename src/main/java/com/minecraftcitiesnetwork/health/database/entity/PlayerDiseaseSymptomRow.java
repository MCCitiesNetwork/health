package com.minecraftcitiesnetwork.health.database.entity;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerDiseaseSymptomRow(
        @NotNull UUID playerUuid,
        @NotNull String diseaseId,
        @NotNull String symptomId
) {
}
