package com.minecraftcitiesnetwork.health.essentials;

import org.bukkit.entity.Player;

import javax.annotation.Nonnull;

public interface AfkChecker {

    boolean isAfk(@Nonnull Player player);
}
