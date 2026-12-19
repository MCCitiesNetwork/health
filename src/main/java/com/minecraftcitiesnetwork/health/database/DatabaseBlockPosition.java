package com.minecraftcitiesnetwork.health.database;

import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

public record DatabaseBlockPosition(@NotNull UUID worldUID, int x, int y, int z) {

    public static DatabaseBlockPosition of(@NotNull Location location) {
        World world = Objects.requireNonNull(location.getWorld(), "Location cannot have a null world!");
        return new DatabaseBlockPosition(world.getUID(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
}
