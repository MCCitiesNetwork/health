package com.minecraftcitiesnetwork.health.essentials;

import org.bukkit.entity.Player;

import javax.annotation.Nonnull;

public final class NoOpAfkChecker implements AfkChecker {

    public static final NoOpAfkChecker INSTANCE = new NoOpAfkChecker();

    private NoOpAfkChecker() {
    }

    @Override
    public boolean isAfk(@Nonnull Player player) {
        return false;
    }
}
