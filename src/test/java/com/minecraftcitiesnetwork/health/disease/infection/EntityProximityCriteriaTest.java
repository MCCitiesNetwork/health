package com.minecraftcitiesnetwork.health.disease.infection;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class EntityProximityCriteriaTest {

    @RegisterExtension
    private final TestState testState = new TestState();

    @Test
    void eachMobInfectsOnlyWithinItsOwnDistance() {
        OnlinePlayer player = this.testState.createOnlinePlayer();
        Location location = player.getPlayer().getLocation();
        InfectionCriteria criteria = new EntityProximityCriteria(
                new EntityProximityData(Map.of(EntityType.ZOMBIE, 3, EntityType.PIG, 20)));

        location.getWorld().spawnEntity(location.clone().add(10, 0, 0), EntityType.ZOMBIE);
        Assertions.assertFalse(criteria.canInfect(player));

        location.getWorld().spawnEntity(location.clone().add(2, 0, 0), EntityType.ZOMBIE);
        Assertions.assertTrue(criteria.canInfect(player));
    }

    @Test
    void aMobWithAWideDistanceInfectsFromAfar() {
        OnlinePlayer player = this.testState.createOnlinePlayer();
        Location location = player.getPlayer().getLocation();
        InfectionCriteria criteria = new EntityProximityCriteria(
                new EntityProximityData(Map.of(EntityType.ZOMBIE, 3, EntityType.PIG, 20)));

        location.getWorld().spawnEntity(location.clone().add(10, 0, 0), EntityType.PIG);

        Assertions.assertTrue(criteria.canInfect(player));
    }
}
