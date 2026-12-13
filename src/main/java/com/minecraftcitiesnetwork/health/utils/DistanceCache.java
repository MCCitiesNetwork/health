package com.minecraftcitiesnetwork.health.utils;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DistanceCache {

    private final Map<UUID, Double> distances;

    private DistanceCache(Map<UUID, Double> distances) {
        this.distances = distances;
    }

    public static DistanceCache createForOnlinePlayers(@NotNull Player player) {
        return create(player, player.getServer().getOnlinePlayers());
    }

    public static DistanceCache create(@NotNull Player player, Collection<? extends Entity> entities) {
        World world = player.getWorld();
        Location location = player.getLocation();
        Map<UUID, Double> distances = new HashMap<>();
        for (Entity entity : entities) {
            if (!entity.getWorld().equals(world)) {
                continue;
            }
            double distanceSquared = entity.getLocation().distanceSquared(location);
            distances.put(entity.getUniqueId(), distanceSquared);
        }
        return new DistanceCache(distances);
    }

    public Collection<UUID> getInRange(double radius) {
        double radiusSquared = radius * radius;
        return this.distances.entrySet().stream()
                .filter(entry -> entry.getValue() <= radiusSquared)
                .map(Map.Entry::getKey)
                .toList();
    }

}
