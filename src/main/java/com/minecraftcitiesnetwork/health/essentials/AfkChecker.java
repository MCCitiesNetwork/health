package com.minecraftcitiesnetwork.health.essentials;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;


public interface AfkChecker {

    boolean isAfk(@NotNull Player player);
}
