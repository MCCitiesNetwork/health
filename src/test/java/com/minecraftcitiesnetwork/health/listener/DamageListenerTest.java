package com.minecraftcitiesnetwork.health.listener;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.infection.MobDamageInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wolf;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.Set;

class DamageListenerTest {

    private TestState testState;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.testState.playerManager().setPlayerFactory(this.testState.playerFactory());
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    @SuppressWarnings({"UnstableApiUsage", "removal"})
    void aBiteIsRecordedAgainstTheMobThatBit() {
        PlayerMock player = this.testState.server().addPlayer();
        this.testState.playerManager().getOrLoadUser(player.getUniqueId(), true);
        this.testState.settle();
        OnlinePlayer victim = this.testState.playerManager().getOnlinePlayer(player);
        Wolf wolf = player.getWorld().spawn(player.getLocation(), Wolf.class);

        new DamageListener(this.testState.playerManager()).onDamageByEntity(new EntityDamageByEntityEvent(wolf, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                DamageSource.builder(DamageType.MOB_ATTACK).withCausingEntity(wolf).withDirectEntity(wolf).build(), 3));

        Assertions.assertTrue(new MobDamageInfectionCriteria(new MobDamageData(Set.of(EntityType.WOLF), 2))
                .canInfect(victim));
    }
}
