package com.minecraftcitiesnetwork.health.manager;

import org.bukkit.plugin.Plugin;

import javax.annotation.Nonnull;

public interface IManager {

    void load(Plugin plugin);

    void unload();

    default void reload(@Nonnull Plugin plugin) {
    }
}
