package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import com.minecraftcitiesnetwork.health.disease.EffectSource;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class PlayerListener implements Listener {
    private final PlayerManager playerManager;

    public PlayerListener(@NotNull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        onlinePlayer.removeEffects();
        onlinePlayer.applyEffects(EffectSource.RESTORED);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.playerManager.loadUser(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.playerManager.endSession(event.getPlayer());
    }
}
