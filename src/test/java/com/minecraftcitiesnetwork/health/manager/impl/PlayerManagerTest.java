package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;
import java.util.concurrent.CompletableFuture;

class PlayerManagerTest {

    private TestState testState;
    private PlayerManager playerManager;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.playerManager = this.testState.playerManager();
        this.playerManager.setPlayerFactory(this.testState.playerFactory());
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void aSuccessfulLoadCreatesASession() {
        PlayerMock player = this.testState.server().addPlayer();

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.getOrLoadUser(player.getUniqueId(), true);
        this.testState.settle();

        Assertions.assertSame(loaded.join(), this.playerManager.getOnlinePlayer(player));
    }

    @Test
    void aFailedLoadCreatesNoSession() {
        // A blank session would be saved over the player's real records.
        PlayerMock player = this.testState.server().addPlayer();
        this.testState.dropTable("PLAYER_DISEASE_LOOKUP");

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.getOrLoadUser(player.getUniqueId(), true);
        this.testState.settle();

        Assertions.assertNull(this.playerManager.getOnlinePlayer(player));
        Assertions.assertTrue(loaded.isCompletedExceptionally());
    }

    @Test
    void aPlayerWhoLeftDuringTheLoadFailsTheFuture() {
        PlayerMock player = this.testState.server().addPlayer();

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.getOrLoadUser(player.getUniqueId(), true);
        player.disconnect();
        this.testState.settle();

        Assertions.assertTrue(loaded.isCompletedExceptionally());
    }

    @Test
    void anInfectedPlayerSpreadsDiseasePastPlayersWithoutASession() {
        // A player has no session while their records load, or after a failed load.
        OnlinePlayer infected = this.testState.createOnlinePlayer();
        Disease disease = this.testState.createDisease("contagious", new InfectionData(0, List.of()),
                new TransmissionData(100, 10), List.of());
        infected.addDisease(disease);
        this.testState.server().addPlayer();
        this.testState.server().addPlayer();

        Assertions.assertDoesNotThrow(infected::tickMiddle);
    }
}
