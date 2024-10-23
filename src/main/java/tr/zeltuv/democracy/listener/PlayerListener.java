/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.plugin.Plugin
 */
package tr.zeltuv.democracy.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TemperatureModifiers;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;

import javax.annotation.Nonnull;

public class PlayerListener implements Listener {
    private final PlayerManager playerManager;

    public PlayerListener(@Nonnull Plugin plugin, @Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        onlinePlayer.removeTransientEffects();
        onlinePlayer.applyTransientEffects();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.playerManager.getOrLoadUser(player.getUniqueId(), true)
                .thenAccept(OnlinePlayer::applyTransientEffects);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        BiomeModifier biomeModifier = TemperatureModifiers.BIOME_MODIFIER;
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        biomeModifier.resetBiomeData(onlinePlayer);
        onlinePlayer.shutdownTasks();
        this.playerManager.removeOnlinePlayer(player, true);
    }
}

