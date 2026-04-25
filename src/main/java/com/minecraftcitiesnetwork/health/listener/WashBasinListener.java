package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;

import javax.annotation.Nonnull;
import java.time.Instant;

public class WashBasinListener implements Listener {

    private final WashBasinController controller;
    private final PlayerManager playerManager;

    public WashBasinListener(@Nonnull WashBasinController controller, @Nonnull PlayerManager playerManager) {
        this.controller = controller;
        this.playerManager = playerManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(@Nonnull BlockBreakEvent event) {
        this.controller.removePositionAsync(event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(@Nonnull PlayerInteractEvent event) {
        if (event.getInteractionPoint() == null || !this.controller.isWashBasin(event.getInteractionPoint())) {
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(event.getPlayer());
        if (onlinePlayer == null) {
            return;
        }
        KeyValueStore valueStore = onlinePlayer.keyValueStore();
        valueStore.value(WashBasinController.WASH_BASIN_LAST_INTERACTION, Instant.now());
    }

}
