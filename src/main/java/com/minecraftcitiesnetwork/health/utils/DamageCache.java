package com.minecraftcitiesnetwork.health.utils;

import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DamageCache {

    private final Map<UUID, DamageValues> playerCache = new HashMap<>();

    public void damage(@NotNull UUID player, @NotNull EntityDamageEvent.DamageCause cause, double damage) {
        DamageValues values = this.playerCache.computeIfAbsent(player, unused -> new DamageValues());
        values.damage(cause, damage);
    }

    @NotNull
    public Map<EntityDamageEvent.DamageCause, Double> damageValues(@NotNull UUID player) {
        DamageValues values = this.playerCache.get(player);
        if (values == null) {
            return Collections.emptyMap();
        }
        return values.values();
    }

    public void clear() {
        this.playerCache.values().forEach(DamageValues::clear);
    }

    public void clear(@NotNull UUID player) {
        this.playerCache.remove(player);
    }

    private static class DamageValues {
        private final Map<EntityDamageEvent.DamageCause, Double> values = new EnumMap<>(EntityDamageEvent.DamageCause.class);

        public void damage(@NotNull EntityDamageEvent.DamageCause cause, double damage) {
            this.values.put(cause, damage);
        }

        @NotNull
        public Map<EntityDamageEvent.DamageCause, Double> values() {
            return new EnumMap<>(this.values);
        }

        public void clear() {
            this.values.clear();
        }

    }

}
