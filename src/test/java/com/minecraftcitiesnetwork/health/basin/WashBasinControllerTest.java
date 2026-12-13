package com.minecraftcitiesnetwork.health.basin;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

class WashBasinControllerTest {

    private TestState testState;
    private WashBasinController controller;
    private Location location;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.location = new Location(this.testState.server().addSimpleWorld("world"), 1, 2, 3);
        this.controller = new WashBasinController(this.testState.plugin(), this.testState.databaseExecutor(),
                this.testState.mainThreadExecutor(),
                this.testState.blockDatabaseAdapter());
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void aPlacedBasinIsStoredBeforeTheExecutorCloses() {
        this.controller.addPositionAsync(this.location);
        this.testState.databaseExecutor().close(Duration.ofSeconds(5));

        Assertions.assertEquals(List.of(DatabaseBlockPosition.of(this.location)),
                this.testState.blockDatabaseAdapter().getAllPositions(this.location.getWorld().getUID()));
    }

    @Test
    void aReloadReadsTheStoredBasins() {
        this.testState.blockDatabaseAdapter().insertBlockPositions(
                List.of(DatabaseBlockPosition.of(this.location)));

        this.controller.reload();
        this.testState.settle();

        Assertions.assertTrue(this.controller.isWashBasin(this.location));
    }

    @Test
    void aFailedReloadKeepsTheKnownBasins() {
        this.testState.blockDatabaseAdapter().insertBlockPositions(
                List.of(DatabaseBlockPosition.of(this.location)));
        this.controller.reload();
        this.testState.settle();
        this.testState.dropTable("BlockPosition");

        this.controller.reload();
        this.testState.settle();

        Assertions.assertTrue(this.controller.isWashBasin(this.location));
    }
}
