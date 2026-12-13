package com.minecraftcitiesnetwork.health.essentials;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface AfkChecker {

    boolean isAfk(@NotNull Player player);

    /** Asks Essentials when it is installed. Without it nobody is ever AFK. */
    @NotNull
    static AfkChecker find(@NotNull Plugin plugin) {
        Plugin essentials = plugin.getServer().getPluginManager().getPlugin("Essentials");
        if (essentials != null && essentials.isEnabled()) {
            try {
                return new EssentialsAfkChecker(essentials);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning(ex.getMessage() + "; AFK checks are disabled.");
            }
        }
        return player -> false;
    }
}
