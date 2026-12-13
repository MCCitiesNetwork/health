package com.minecraftcitiesnetwork.health.manager.impl;

import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.essentials.AfkChecker;
import com.minecraftcitiesnetwork.health.essentials.EssentialsAfkChecker;
import com.minecraftcitiesnetwork.health.essentials.NoOpAfkChecker;
import com.minecraftcitiesnetwork.health.manager.IManager;
import org.jetbrains.annotations.NotNull;


public class EssentialsManager implements IManager {

    private AfkChecker afkChecker = NoOpAfkChecker.INSTANCE;

    private static boolean essentialsEnabled(@NotNull Plugin plugin) {
        Plugin essentials = plugin.getServer().getPluginManager().getPlugin("Essentials");
        return essentials != null && essentials.isEnabled();
    }

    @Override
    public void load(@NotNull Plugin plugin) {
        if (!essentialsEnabled(plugin)) {
            this.afkChecker = NoOpAfkChecker.INSTANCE;
            return;
        }
        Plugin essentialsPlugin = plugin.getServer().getPluginManager().getPlugin("Essentials");
        if (essentialsPlugin == null) {
            this.afkChecker = NoOpAfkChecker.INSTANCE;
            return;
        }
        try {
            this.afkChecker = new EssentialsAfkChecker(essentialsPlugin);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning(ex.getMessage() + "; AFK checks are disabled.");
            this.afkChecker = NoOpAfkChecker.INSTANCE;
        }
    }

    @Override
    public void unload() {
        this.afkChecker = NoOpAfkChecker.INSTANCE;
    }

    /**
     * Returns whether Essentials reports the player as AFK. When Essentials is not installed, always
     * returns {@code false}.
     */
    public boolean isAfk(@NotNull org.bukkit.entity.Player player) {
        return this.afkChecker.isAfk(player);
    }
}
