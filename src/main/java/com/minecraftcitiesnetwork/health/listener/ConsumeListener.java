package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import com.minecraftcitiesnetwork.health.disease.infection.ConsumedItem;
import com.minecraftcitiesnetwork.health.disease.infection.ConsumptionInfectionCriteria;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import org.jetbrains.annotations.NotNull;


public class ConsumeListener implements Listener {
    private final PlayerManager playerManager;

    public ConsumeListener(@NotNull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        ItemStack consumed = event.getItem();
        KeyValueStore keyValueStore = onlinePlayer.transientKVStore();
        ConsumedItem item = new ConsumedItem(consumed.getType(), NexoItems.idFromItem(consumed));
        keyValueStore.value(ConsumptionInfectionCriteria.KEY_LAST_CONSUMED_ITEM, item);
    }
}

