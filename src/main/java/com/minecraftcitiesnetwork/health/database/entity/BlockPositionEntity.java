package com.minecraftcitiesnetwork.health.database.entity;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record BlockPositionEntity(
        @NotNull UUID worldId,
        int x,
        int y,
        int z
) {
}
