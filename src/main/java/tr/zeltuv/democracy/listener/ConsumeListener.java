/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerItemConsumeEvent
 */
package tr.zeltuv.democracy.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.infection.ConsumptionInfectionCriteria;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

public class ConsumeListener implements Listener {
    private final DiseasePlugin diseasePlugin;

    public ConsumeListener(DiseasePlugin diseasePlugin) {
        this.diseasePlugin = diseasePlugin;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.diseasePlugin.userManager.getUsers().get(player);
        ItemStack consumed = event.getItem();
        KeyValueStore keyValueStore = onlinePlayer.keyValueStore();
        keyValueStore.value(ConsumptionInfectionCriteria.KEY_LAST_CONSUMED_ITEM, consumed);
    }
}

