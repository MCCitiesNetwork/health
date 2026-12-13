package com.minecraftcitiesnetwork.health.manager.impl;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class PlayerUpdateTask implements Runnable {

    private final PlayerManager playerManager;

    public PlayerUpdateTask(@NotNull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public BukkitTask scheduleTask(@NotNull Plugin plugin) {
        return plugin.getServer().getScheduler().runTaskTimer(plugin, this, 0, 20L);
    }

    @Override
    public void run() {
        Collection<OnlinePlayer> onlinePlayers = this.playerManager.onlinePlayers();
        onlinePlayers.forEach(OnlinePlayer::tickStart);
        onlinePlayers.forEach(OnlinePlayer::tickMiddle);
        onlinePlayers.forEach(OnlinePlayer::tickEnd);
    }
}
