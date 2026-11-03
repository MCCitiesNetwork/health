package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.DiseaseTestUtil;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VaccineExpiryTest {

    private static final String DISEASE_ID = "test-flu";
    private static final String VACCINE_ID = "test-flu-shot";

    private TestState testState;
    private Disease disease;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        var diseaseManager = this.testState.diseaseManager();
        this.disease = DiseaseTestUtil.mockDisease(this.testState, DISEASE_ID, true);
        diseaseManager.diseaseRegistry().register(this.disease);
        diseaseManager.vaccineRegistry().register(DiseaseTestUtil.mockVaccine(this.testState, VACCINE_ID, List.of(DISEASE_ID)));
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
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
