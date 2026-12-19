package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;

import java.time.Instant;

public record VaccineRecord(@NotNull String vaccineId, @NotNull Instant protectionExpiry) {
}
