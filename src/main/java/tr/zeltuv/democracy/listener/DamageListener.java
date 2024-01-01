/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package tr.zeltuv.democracy.listener;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.infection.DamageInfection;
import tr.zeltuv.democracy.disease.infection.MobDamageInfection;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

public class DamageListener
implements Listener {
    private DiseasePlugin plugin;
    private DiseaseManager diseaseManager;

    public DamageListener(DiseasePlugin diseasePlugin, DiseaseManager diseaseManager) {
        this.plugin = diseasePlugin;
        this.diseaseManager = diseaseManager;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        OnlinePlayer onlinePlayer = this.plugin.userManager.getUsers().get(player);
        if (onlinePlayer == null) {
            return;
        }
        EntityDamageEvent.DamageCause damageCause = event.getCause();
        double damage = event.getFinalDamage();
        for (DamageInfection value : this.diseaseManager.getDamageDiseases().values()) {
            if (!value.getDamages().containsKey(damageCause) || !(value.getDamages().get(damageCause) <= damage) || onlinePlayer.getDiseases().containsKey(value.getId())) continue;
            value.infectOnChance(onlinePlayer);
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        OnlinePlayer onlinePlayer = this.plugin.userManager.getUsers().get(player);
        if (onlinePlayer == null) {
            return;
        }
        EntityType entityType = event.getDamager().getType();
        double damage = event.getFinalDamage();
        for (MobDamageInfection value : this.diseaseManager.getMobDamageDiseases().values()) {
            if (value.getEntityType() != entityType || !(damage >= value.getDamage()) || onlinePlayer.getDiseases().containsKey(value.getId())) continue;
            value.infectOnChance(onlinePlayer);
        }
    }
}

