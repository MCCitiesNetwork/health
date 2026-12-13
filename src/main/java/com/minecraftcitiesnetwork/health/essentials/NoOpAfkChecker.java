package com.minecraftcitiesnetwork.health.essentials;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;


public final class NoOpAfkChecker implements AfkChecker {

    public static final NoOpAfkChecker INSTANCE = new NoOpAfkChecker();

    private NoOpAfkChecker() {
    }

    @Override
    public boolean isAfk(@NotNull Player player) {
        return false;
    }
}
