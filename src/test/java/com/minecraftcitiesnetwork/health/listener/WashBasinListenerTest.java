package com.minecraftcitiesnetwork.health.listener;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class WashBasinListenerTest {

    private TestState testState;
    private WashBasinListener listener;
    private PlayerMock player;
    private Block basin;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.testState.playerManager().setPlayerFactory(this.testState.playerFactory());
        this.player = this.testState.server().addPlayer();
        this.testState.playerManager().getOrLoadUser(this.player.getUniqueId(), true);
        this.basin = this.player.getWorld().getBlockAt(10, 5, 10);
        this.basin.setType(Material.CAULDRON);
        WashBasinController controller = new WashBasinController(this.testState.plugin(),
                this.testState.databaseExecutor(), this.testState.mainThreadExecutor(),
                this.testState.blockDatabaseAdapter());
        controller.addPositionAsync(this.basin.getLocation());
        this.testState.settle();
        this.listener = new WashBasinListener(controller, this.testState.playerManager(),
                this.testState.messageContainer());
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @ParameterizedTest
    @EnumSource(names = {"UP", "DOWN", "NORTH", "SOUTH", "EAST", "WEST"})
    void aClickOnAnyFaceWashes(BlockFace face) {
        click(Action.RIGHT_CLICK_BLOCK, face);

        Assertions.assertTrue(washed());
    }

    @Test
    void hittingTheBasinDoesNotWash() {
        click(Action.LEFT_CLICK_BLOCK, BlockFace.UP);

        Assertions.assertFalse(washed());
    }

    /** Clicks the middle of a face. The server reports a point for right clicks only. */
    private void click(Action action, BlockFace face) {
        Vector point = new Vector(0.5, 0.5, 0.5).add(face.getDirection().multiply(0.5));
        this.listener.onPlayerInteract(new PlayerInteractEvent(this.player, action, null, this.basin, face,
                EquipmentSlot.HAND, action == Action.RIGHT_CLICK_BLOCK ? point : null));
    }

    private boolean washed() {
        return this.testState.playerManager().getOnlinePlayer(this.player).keyValueStore()
                .value(WashBasinController.WASH_BASIN_LAST_INTERACTION).isPresent();
    }
}
