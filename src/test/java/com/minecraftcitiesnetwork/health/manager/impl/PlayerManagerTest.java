package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import net.kyori.adventure.text.format.NamedTextColor;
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
        Assertions.assertTrue(this.playerManager.loadFailed(player));

        this.playerManager.endSession(player);
        Assertions.assertFalse(this.playerManager.loadFailed(player));
    }

    @Test
    void stoppingTheServerEndsEveryEffect() {
        // The server saves players after it disables plugins, and their glow with them.
        OnlinePlayer player = this.testState.joinedPlayer();
        this.playerManager.load(this.testState.plugin());
        Symptom glow = TestModels.symptom("glow", new GlowAction(-1, NamedTextColor.RED, 0));
        this.testState.diseaseManager().symptomRegistry().register(glow);
        player.addDisease(TestModels.diseaseWith("shine", glow));
        Assertions.assertTrue(player.getPlayer().isGlowing());

        this.playerManager.unload();

        Assertions.assertFalse(player.getPlayer().isGlowing());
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
