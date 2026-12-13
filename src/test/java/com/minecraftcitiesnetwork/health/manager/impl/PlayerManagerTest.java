package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.concurrent.CompletableFuture;

class PlayerManagerTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private final PlayerManager playerManager = this.testState.playerManager();

    @Test
    void aSuccessfulLoadCreatesASession() {
        PlayerMock player = this.testState.server().addPlayer();

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.loadUser(player);
        this.testState.settle();

        Assertions.assertSame(loaded.join(), this.playerManager.getOnlinePlayer(player));
    }

    @Test
    void aFailedLoadCreatesNoSession() {
        // A blank session would be saved over the player's real records.
        PlayerMock player = this.testState.server().addPlayer();
        this.testState.dropTable("PlayerDisease");

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.loadUser(player);
        this.testState.settle();

        Assertions.assertNull(this.playerManager.getOnlinePlayer(player));
        Assertions.assertTrue(loaded.isCompletedExceptionally());
    }

    @Test
    void aPlayerWhoLeftDuringTheLoadFailsTheFuture() {
        PlayerMock player = this.testState.server().addPlayer();

        CompletableFuture<OnlinePlayer> loaded = this.playerManager.loadUser(player);
        player.disconnect();
        this.testState.settle();

        Assertions.assertTrue(loaded.isCompletedExceptionally());
    }

    @Test
    void aLoadFromBeforeARejoinStartsNoSession() {
        PlayerMock left = this.testState.server().addPlayer();
        CompletableFuture<OnlinePlayer> first = this.playerManager.loadUser(left);
        left.disconnect();
        PlayerMock rejoined = new PlayerMock(this.testState.server(), left.getName(), left.getUniqueId());
        this.testState.server().addPlayer(rejoined);
        CompletableFuture<OnlinePlayer> second = this.playerManager.loadUser(rejoined);
        this.testState.settle();

        Assertions.assertTrue(first.isCompletedExceptionally());
        Assertions.assertSame(second.join(), this.playerManager.getOnlinePlayer(rejoined));
        Assertions.assertSame(rejoined, second.join().getPlayer());
    }

    @Test
    void anInfectedPlayerSpreadsDiseasePastPlayersWithoutASession() {
        // A player has no session while their records load, or after a failed load.
        OnlinePlayer infected = this.testState.createOnlinePlayer();
        Disease disease = TestModels.disease("contagious", new TransmissionData(100, 10));
        this.testState.diseaseManager().diseaseRegistry().register(disease);
        infected.addDisease(disease);
        this.testState.server().addPlayer();
        this.testState.server().addPlayer();

        Assertions.assertDoesNotThrow(infected::tickMiddle);
    }
}
