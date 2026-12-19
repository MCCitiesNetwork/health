package com.minecraftcitiesnetwork.health.listener;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;

class WashBasinListenerTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private WashBasinListener listener;
    private OnlinePlayer player;
    private Block basin;

    @BeforeEach
    void init() {
        this.player = this.testState.joinedPlayer();
        this.basin = this.player.getPlayer().getWorld().getBlockAt(10, 5, 10);
        this.basin.setType(Material.CAULDRON);
        WashBasinController controller = new WashBasinController(this.testState.databaseExecutor(),
                this.testState.blockDatabaseAdapter());
        controller.addPositionAsync(this.basin.getLocation());
        this.testState.settle();
        this.listener = new WashBasinListener(controller, this.testState.handWashes(), this.testState.playerManager(),
                this.testState.pluginConfiguration(), this.testState.messageContainer());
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

    @Test
    void theOffHandsShareOfAClickIsIgnored() {
        // The server reports a right click once for each hand.
        click(Action.RIGHT_CLICK_BLOCK, BlockFace.UP, EquipmentSlot.OFF_HAND);

        Assertions.assertFalse(washed());
    }

    private void click(Action action, BlockFace face) {
        click(action, face, EquipmentSlot.HAND);
    }

    /** Clicks the middle of a face. The server reports a point for right clicks only. */
    private void click(Action action, BlockFace face, EquipmentSlot hand) {
        Vector point = new Vector(0.5, 0.5, 0.5).add(face.getDirection().multiply(0.5));
        this.listener.onPlayerInteract(new PlayerInteractEvent(this.player.getPlayer(), action, null, this.basin, face,
                hand, action == Action.RIGHT_CLICK_BLOCK ? point : null));
    }

    private boolean washed() {
        return this.testState.handWashes().washedSince(this.player.getPlayer().getUniqueId(), Instant.EPOCH);
    }
}
