package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;


public record EntityDamageIncident(@NotNull Entity source, double damage) {
}
