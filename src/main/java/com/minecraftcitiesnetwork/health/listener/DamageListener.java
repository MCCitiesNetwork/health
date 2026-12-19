package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.entity.Entity;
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
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;

public class DamageListener implements Listener {
    private final PlayerManager playerManager;

    public DamageListener(@NotNull PlayerManager playerManager) {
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
        onlinePlayer.transientKVStore()
                .getOrCreate(DamageInfectionCriteria.KEY_RECENT_DAMAGE,
                        () -> new EnumMap<>(EntityDamageEvent.DamageCause.class))
                .put(damageCause, damage);
        if (event instanceof EntityDamageByEntityEvent byEntity) {
            onlinePlayer.transientKVStore().value(MobDamageInfectionCriteria.KEY_ENTITY_DAMAGE_INCIDENT,
                    new EntityDamageIncident(causingEntity(byEntity), damage));
        }
    }

    /** The mob behind the hit: the skeleton rather than its arrow. The damager when nothing else caused it. */
    @SuppressWarnings("UnstableApiUsage")
    private static @NotNull Entity causingEntity(@NotNull EntityDamageByEntityEvent event) {
        Entity causing = event.getDamageSource().getCausingEntity();
        return causing != null ? causing : event.getDamager();
    }
}
