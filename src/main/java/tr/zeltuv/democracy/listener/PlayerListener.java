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
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.ModifierEnum;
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
        onlinePlayer.removeTransientEffects();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.playerManager.getOrLoadUser(player.getUniqueId(), true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        BiomeModifier biomeModifier = (BiomeModifier)ModifierEnum.BIOME.getModifier();
        biomeModifier.getUserBiomeDatas().remove(player);
        this.playerManager.removeOnlinePlayer(player, true);
    }
}

