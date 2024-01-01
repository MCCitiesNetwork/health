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

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.temperature.ModifierEnum;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;

public class PlayerListener
implements Listener {
    private DiseasePlugin plugin;

    public PlayerListener(DiseasePlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)plugin);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.plugin.userManager.getUsers().get(player);
        for (Disease value : onlinePlayer.getDiseases().values()) {
            for (Action action : value.getActionList()) {
                action.remove(player);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.plugin.initPlayer(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.plugin.userManager.getUsers().get(player);
        BiomeModifier biomeModifier = (BiomeModifier)ModifierEnum.BIOME.getModifier();
        biomeModifier.getUserBiomeDatas().remove(player);
        onlinePlayer.stop();
    }
}

