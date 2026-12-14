package com.minecraftcitiesnetwork.health.listener;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class PlayerListener implements Listener {
    private final PlayerManager playerManager;

    public PlayerListener(@NotNull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    /** Not PlayerRespawnEvent: the server clears potion effects after it. */
    @EventHandler
    public void onRespawn(PlayerPostRespawnEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        onlinePlayer.restoreAfterRespawn();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.playerManager.loadUser(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.playerManager.endSession(event.getPlayer());
    }
}
