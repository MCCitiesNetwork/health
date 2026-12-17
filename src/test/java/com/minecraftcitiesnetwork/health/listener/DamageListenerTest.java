package com.minecraftcitiesnetwork.health.listener;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.infection.MobDamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Wolf;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.Set;

class DamageListenerTest {

    @RegisterExtension
    private final TestState testState = new TestState();

    @Test
    @SuppressWarnings({"UnstableApiUsage", "removal"})
    void aBiteIsRecordedAgainstTheMobThatBit() {
        OnlinePlayer victim = this.testState.joinedPlayer();
        Player player = victim.getPlayer();
        Wolf wolf = player.getWorld().spawn(player.getLocation(), Wolf.class);

        new DamageListener(this.testState.playerManager()).onDamage(new EntityDamageByEntityEvent(wolf, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                DamageSource.builder(DamageType.MOB_ATTACK).withCausingEntity(wolf).withDirectEntity(wolf).build(), 3));

        Assertions.assertTrue(new MobDamageInfectionCriteria(new MobDamageData(Set.of(EntityType.WOLF), 2))
                .canInfect(victim));
    }

    @Test
    @SuppressWarnings({"UnstableApiUsage", "removal"})
    void anArrowIsRecordedAgainstTheMobThatShotIt() {
        OnlinePlayer victim = this.testState.joinedPlayer();
        Player player = victim.getPlayer();
        Skeleton skeleton = player.getWorld().spawn(player.getLocation(), Skeleton.class);
        Arrow arrow = player.getWorld().spawn(player.getLocation(), Arrow.class);

        new DamageListener(this.testState.playerManager()).onDamage(new EntityDamageByEntityEvent(arrow, player,
                EntityDamageEvent.DamageCause.PROJECTILE,
                DamageSource.builder(DamageType.ARROW).withCausingEntity(skeleton).withDirectEntity(arrow).build(), 3));

        Assertions.assertTrue(new MobDamageInfectionCriteria(new MobDamageData(Set.of(EntityType.SKELETON), 2))
                .canInfect(victim));
    }
}
