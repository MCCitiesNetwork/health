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
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.infection.ConsumeInfection;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

public class ConsumeListener
implements Listener {
    private DiseasePlugin diseasePlugin;
    private DiseaseManager diseaseManager;

    public ConsumeListener(DiseasePlugin diseasePlugin, DiseaseManager diseaseManager) {
        this.diseasePlugin = diseasePlugin;
        this.diseaseManager = diseaseManager;
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        OnlinePlayer onlinePlayer = this.diseasePlugin.userManager.getUsers().get(player);
        for (ConsumeInfection value : this.diseaseManager.getConsumeDiseases().values()) {
            if (!value.getMaterials().contains(event.getItem().getType()) || onlinePlayer.getDiseases().containsKey(value.getId())) continue;
            value.infectOnChance(onlinePlayer);
        }
    }
}

