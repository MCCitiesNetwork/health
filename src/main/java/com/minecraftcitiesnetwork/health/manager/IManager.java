package com.minecraftcitiesnetwork.health.manager;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;


public interface IManager {

    void load(Plugin plugin);

    void unload();

    default void reload(@NotNull Plugin plugin) {
    }
}
