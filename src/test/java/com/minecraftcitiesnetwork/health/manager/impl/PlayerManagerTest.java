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


class PlayerManagerTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private final PlayerManager playerManager = this.testState.playerManager();

    @Test
    void aFailedLoadCreatesNoSession() {
        // A blank session would be saved over the player's real records.
        PlayerMock player = this.testState.server().addPlayer();
        this.testState.dropTable("PlayerDisease");

        this.playerManager.loadUser(player);
        this.testState.settle();

        Assertions.assertNull(this.playerManager.getOnlinePlayer(player));
    }

    @Test
    void aPlayerWhoLeftDuringTheLoadGetsNoSession() {
        PlayerMock player = this.testState.server().addPlayer();

        this.playerManager.loadUser(player);
        player.disconnect();
        this.testState.settle();

        Assertions.assertNull(this.playerManager.getOnlinePlayer(player));
    }

    @Test
    void aLoadFromBeforeARejoinStartsNoSession() {
        PlayerMock left = this.testState.server().addPlayer();
        this.playerManager.loadUser(left);
        left.disconnect();
        PlayerMock rejoined = new PlayerMock(this.testState.server(), left.getName(), left.getUniqueId());
        this.testState.server().addPlayer(rejoined);
        this.testState.settle();
        Assertions.assertNull(this.playerManager.getOnlinePlayer(rejoined));

        this.playerManager.loadUser(rejoined);
        this.testState.settle();
        Assertions.assertSame(rejoined, this.playerManager.getOnlinePlayer(rejoined).getPlayer());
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
