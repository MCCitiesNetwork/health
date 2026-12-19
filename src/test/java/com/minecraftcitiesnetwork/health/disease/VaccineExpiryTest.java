package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.time.Instant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class VaccineExpiryTest {

    private static final String VACCINE_ID = "test-flu-shot";

    @RegisterExtension
    private final TestState testState = new TestState();
    private Disease disease;

    @BeforeEach
    void init() {
        var diseaseManager = this.testState.diseaseManager();
        this.disease = TestModels.disease("test-flu");
        diseaseManager.diseaseRegistry().register(this.disease);
        diseaseManager.vaccineRegistry().register(TestModels.vaccine(VACCINE_ID, this.disease));
    }

    @Test
    void aRestoredVaccineExpiresAtItsSavedExpiry() {
        OnlinePlayer player = this.testState.createOnlinePlayer();
        player.getPlayerData().addVaccine(new VaccineRecord(VACCINE_ID, Instant.now().minusSeconds(1)));
        player.reload();

        player.checkVaccinationStatus();

        Assertions.assertTrue(player.isVulnerableTo(this.disease));
        Assertions.assertTrue(player.getPlayerData().vaccines().isEmpty());
    }

    @Test
    void aRestoredVaccineProtectsUntilItsSavedExpiry() {
        OnlinePlayer player = this.testState.createOnlinePlayer();
        player.getPlayerData().addVaccine(new VaccineRecord(VACCINE_ID, Instant.now().plusSeconds(60)));
        player.reload();

        player.checkVaccinationStatus();

        Assertions.assertFalse(player.isVulnerableTo(this.disease));
    }
}
