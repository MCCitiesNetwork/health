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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DatabaseBlockPosition position)) return false;
        return x == position.x && y == position.y && z == position.z && Objects.equals(worldUID,
                position.worldUID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldUID, x, y, z);
    }

    @Override
    public String toString() {
        return "DatabaseBlockPosition{" +
                "worldUID=" + worldUID +
                ", x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }
}
