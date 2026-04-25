package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import com.minecraftcitiesnetwork.health.disease.infection.DamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.infection.MobDamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.DamageCache;

import javax.annotation.Nonnull;
import java.util.Optional;

public class DamageListener implements Listener {
    private final PlayerManager playerManager;

    public DamageListener(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        EntityDamageEvent.DamageCause damageCause = event.getCause();
        double damage = event.getFinalDamage();
        DamageCache damageCache = onlinePlayer.transientKVStore()
                .getOrCreate(DamageInfectionCriteria.KEY_DAMAGE_CACHE, DamageCache::new);
        damageCache.damage(player.getUniqueId(), damageCause, damage);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        double damage = event.getFinalDamage();
        EntityDamageIncident damageIncident = new EntityDamageIncident(event.getEntity(), damage);
        onlinePlayer.transientKVStore().value(MobDamageInfectionCriteria.KEY_ENTITY_DAMAGE_INCIDENT, damageIncident);
    }
}

