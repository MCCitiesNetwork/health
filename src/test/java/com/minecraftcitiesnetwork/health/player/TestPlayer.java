package com.minecraftcitiesnetwork.health.player;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.minecraftcitiesnetwork.health.DiseaseTestUtil;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Vaccine;

import java.util.Collections;
import java.util.List;

class TestPlayer {

    private TestState testState;

    @BeforeEach
    public void init() {
        testState = new TestState();
    }

    @AfterEach
    public void teardown() {
        testState.teardown();
        testState = null;
    }

    @Test
    void testOnlinePlayerGetDiseasesImmutable() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        DiseaseTestUtil.assertMapImmutable(onlinePlayer.getDiseases(), disease.getId(), disease);
    }

    @Test
    void testOnlinePlayerGetVaccinesImmutable() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        Vaccine vaccine = DiseaseTestUtil.mockVaccine(testState, "dummy-vaccine", Collections.emptyList());
        DiseaseTestUtil.assertMapImmutable(onlinePlayer.getVaccines(), vaccine.id(), vaccine);
    }

    @Test
    void testOnlinePlayerReloadDiseasesPersist() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();

        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        var diseaseRegistry = testState.diseaseManager().diseaseRegistry();

        diseaseRegistry.register(disease);

        onlinePlayer.addDisease(disease);
        Assertions.assertTrue(onlinePlayer.isInfected(disease));

        onlinePlayer.reload();

        Assertions.assertTrue(onlinePlayer.isInfected(disease));
    }

    @Test
    void testOnlinePlayerVaccinesDiseasesPersist() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();

        Vaccine vaccine = DiseaseTestUtil.mockVaccine(testState, "dummy-vaccine", Collections.emptyList());
        var vaccineRegistry = testState.diseaseManager().vaccineRegistry();

        vaccineRegistry.register(vaccine);

        onlinePlayer.addVaccine(vaccine);
        Assertions.assertTrue(onlinePlayer.isVaccinated(vaccine));

        onlinePlayer.reload();

        Assertions.assertTrue(onlinePlayer.isVaccinated(vaccine));
    }

    @Test
    void testOnlinePlayerVaccination() {
        var vaccineRegistry = testState.diseaseManager().vaccineRegistry();

        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();

        Vaccine vaccine = DiseaseTestUtil.mockVaccine(testState, "dummy-vaccine", Collections.emptyList());
        vaccineRegistry.register(vaccine);

        onlinePlayer.addVaccine(vaccine);
        Assertions.assertTrue(onlinePlayer.isVaccinated(vaccine));
        Assertions.assertFalse(onlinePlayer.getVaccines().isEmpty());
    }

    @Test
    void testOnlinePlayerVulnerableWithIncorrectVaccine() {
        var diseaseRegistry = testState.diseaseManager().diseaseRegistry();
        var vaccineRegistry = testState.diseaseManager().vaccineRegistry();

        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();

        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        diseaseRegistry.register(disease);

        Vaccine vaccine = DiseaseTestUtil.mockVaccine(testState, "dummy-vaccine", Collections.emptyList());
        vaccineRegistry.register(vaccine);

        // test default state
        Assertions.assertTrue(onlinePlayer.isVulnerableTo(disease));

        onlinePlayer.addVaccine(vaccine);
        Assertions.assertTrue(onlinePlayer.isVaccinated(vaccine));

        Assertions.assertTrue(onlinePlayer.isVulnerableTo(disease));
        DiseaseTestUtil.assertCanAddDisease(onlinePlayer, disease);
    }

    @Test
    void testOnlinePlayerNotVulnerableWithCorrectVaccine() {
        var diseaseRegistry = testState.diseaseManager().diseaseRegistry();
        var vaccineRegistry = testState.diseaseManager().vaccineRegistry();

        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();

        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        diseaseRegistry.register(disease);


        Vaccine vaccine = DiseaseTestUtil.mockVaccine(testState, "dummy-vaccine", List.of(disease.id()));
        vaccineRegistry.register(vaccine);

        // test default state
        Assertions.assertTrue(onlinePlayer.isVulnerableTo(disease));

        onlinePlayer.addVaccine(vaccine);
        Assertions.assertTrue(onlinePlayer.isVaccinated(vaccine));

        Assertions.assertFalse(onlinePlayer.isVulnerableTo(disease));
        DiseaseTestUtil.assertCannotAddDisease(onlinePlayer, disease);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testOnlinePlayerDiseaseVulnerabilityPermissionBypass(boolean hasBypassPermission) {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, hasBypassPermission);
        Assertions.assertEquals(hasBypassPermission, !onlinePlayer.isVulnerableTo(disease));
    }

    @Test
    void testOnlinePlayerAddAndRemoveDisease() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);

        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());

        DiseaseTestUtil.assertCanAddDisease(onlinePlayer, disease);

        // ensure we cannot add duplicates
        onlinePlayer.addDisease(disease);
        Assertions.assertEquals(1, onlinePlayer.getDiseases().size());

        // try removing diseases
        DiseaseTestUtil.assertCanRemoveDisease(onlinePlayer, disease);
        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());
    }

    @Test
    void testOnlinePlayerCanAddDiseaseWithoutBypass() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, false);
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        DiseaseTestUtil.assertCanAddDisease(onlinePlayer, disease);
    }

    @Test
    void testOnlinePlayerCannotAddDiseaseWithBypass() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, true);
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        DiseaseTestUtil.assertCannotAddDisease(onlinePlayer, disease);
    }

}
