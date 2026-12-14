package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.configuration.Campfire;
import com.minecraftcitiesnetwork.health.configuration.Lava;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class HeatSourceModifierTest {

    private static final Lava LAVA = new Lava(10, 1);
    private static final Campfire NO_CAMPFIRE = new Campfire(5, 0);

    @RegisterExtension
    private final TestState testState = new TestState();
    private OnlinePlayer player;
    private Location location;

    @BeforeEach
    void init() {
        this.player = this.testState.createOnlinePlayer();
        this.location = new Location(this.player.getPlayer().getWorld(), 0.5, 20, 0.5);
        this.player.getPlayer().teleport(this.location);
    }

    private Block blockAt(int distance) {
        return this.location.clone().add(distance, 0, 0).getBlock();
    }

    private void campfireAt(int distance, boolean lit) {
        Lightable campfire = (Lightable) Material.CAMPFIRE.createBlockData();
        campfire.setLit(lit);
        blockAt(distance).setBlockData(campfire);
    }

    private double heat(Campfire campfire, Lava lava) {
        this.player.keyValueStore().clear();
        return new HeatSourceModifier(campfire, lava).getValue(this.player);
    }

    @Test
    void eachSourceWarmsOnlyWithinItsOwnDistance() {
        campfireAt(3, true);
        blockAt(-5).setType(Material.LAVA);
        Assertions.assertEquals(101, heat(new Campfire(3, 100), LAVA));
        Assertions.assertEquals(1, heat(new Campfire(2, 100), LAVA));

        blockAt(-5).setType(Material.AIR);
        blockAt(-6).setType(Material.LAVA);
        Assertions.assertEquals(100, heat(new Campfire(8, 100), LAVA));
    }

    @Test
    void aSourceWithNoHeatDoesNotHideTheOther() {
        campfireAt(-1, true);
        blockAt(1).setType(Material.LAVA_CAULDRON);
        Assertions.assertEquals(1, heat(NO_CAMPFIRE, LAVA));
        Assertions.assertEquals(100, heat(new Campfire(5, 100), new Lava(10, 0)));
    }

    @Test
    void anUnlitCampfireGivesNoHeat() {
        campfireAt(1, false);
        Assertions.assertEquals(0, heat(new Campfire(5, 100), LAVA));
    }

    @Test
    void aHeldLavaBucketAddsToLavaNearby() {
        this.player.getPlayer().getInventory().setItemInMainHand(new ItemStack(Material.LAVA_BUCKET));
        Assertions.assertEquals(10, heat(NO_CAMPFIRE, LAVA));
        blockAt(1).setType(Material.LAVA);
        Assertions.assertEquals(11, heat(NO_CAMPFIRE, LAVA));
    }

    @Test
    void thePlayerIsScannedAgainOnlyOnceTheyMoveToAnotherBlock() {
        HeatSourceModifier modifier = new HeatSourceModifier(NO_CAMPFIRE, LAVA);
        Assertions.assertEquals(0, modifier.getValue(this.player));
        blockAt(3).setType(Material.LAVA);
        this.player.getPlayer().teleport(this.location.clone().add(0.2, 0, 0));
        Assertions.assertEquals(0, modifier.getValue(this.player));

        this.player.getPlayer().teleport(this.location.clone().add(1, 0, 0));
        Assertions.assertEquals(1, modifier.getValue(this.player));
    }

    @Test
    void lavaHeatKeepsItsDecimals() {
        blockAt(1).setType(Material.LAVA);
        this.player.getPlayer().getInventory().setItemInMainHand(new ItemStack(Material.LAVA_BUCKET));

        Assertions.assertEquals(3.6, heat(NO_CAMPFIRE, new Lava(2.4, 1.2)), 1e-9);
    }
}
