package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

class NearbyBlockScannerTest {

    private TestState testState;
    private OnlinePlayer player;
    private Location location;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.player = this.testState.createOnlinePlayer();
        this.location = new Location(this.player.getPlayer().getWorld(), 0.5, 20, 0.5);
        this.player.getPlayer().teleport(this.location);
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void aBlockAtTheRadiusIsFoundAndOneBeyondItIsNot() {
        this.location.clone().add(3, 0, 0).getBlock().setType(Material.LAVA);
        Assertions.assertTrue(scanner("at-radius", 3, new AtomicInteger()).isNear(this.player));
        Assertions.assertFalse(scanner("inside-radius", 2, new AtomicInteger()).isNear(this.player));
    }

    @Test
    void aPlayerIsScannedAgainOnlyOnceTheyMoveToAnotherBlock() {
        AtomicInteger blocksRead = new AtomicInteger();
        NearbyBlockScanner scanner = scanner("counted", 1, blocksRead);
        scanner.isNear(this.player);
        this.player.getPlayer().teleport(this.location.clone().add(0.2, 0, 0));
        scanner.isNear(this.player);
        Assertions.assertEquals(27, blocksRead.get());

        this.player.getPlayer().teleport(this.location.clone().add(1, 0, 0));
        scanner.isNear(this.player);
        Assertions.assertEquals(54, blocksRead.get());
    }

    private static NearbyBlockScanner scanner(String name, int radius, AtomicInteger blocksRead) {
        return new NearbyBlockScanner(name, block -> {
            blocksRead.incrementAndGet();
            return block.getType() == Material.LAVA;
        }, radius);
    }
}
