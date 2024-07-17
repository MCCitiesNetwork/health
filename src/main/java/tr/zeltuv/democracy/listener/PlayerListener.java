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
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.ModifierEnum;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;

import javax.annotation.Nonnull;

public class PlayerListener implements Listener {
    private final UserManager userManager;

    public PlayerListener(@Nonnull Plugin plugin, @Nonnull UserManager userManager) {
        this.userManager = userManager;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(player);
        for (Disease value : onlinePlayer.getDiseases().values()) {
            for (Action action : value.getActionList()) {
                action.remove(player);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.userManager.getOrLoadUser(player.getUniqueId(), true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(player);
        BiomeModifier biomeModifier = (BiomeModifier)ModifierEnum.BIOME.getModifier();
        biomeModifier.getUserBiomeDatas().remove(player);
        onlinePlayer.stop();
        this.userManager.removeOnlinePlayer(player, true);
    }
}

