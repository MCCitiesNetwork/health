package tr.zeltuv.democracy.player;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tr.zeltuv.democracy.DiseaseTestUtil;
import tr.zeltuv.democracy.TestState;
import tr.zeltuv.democracy.disease.Disease;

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

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testOnlinePlayerDiseaseVulnerabilityPermissionBypass(boolean hasBypassPermission) {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, hasBypassPermission);
        Assertions.assertEquals(hasBypassPermission, !onlinePlayer.isVulnerableTo(disease));
    }

    @Test
    void testOnlinePlayerAddDiseaseWithoutBypass() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, false);
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);

        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertTrue(onlinePlayer.isInfected(disease));
        Assertions.assertEquals(1, onlinePlayer.getDiseases().size());

        // ensure we cannot add duplicates
        onlinePlayer.addDisease(disease);
        Assertions.assertEquals(1, onlinePlayer.getDiseases().size());

        Assertions.assertTrue(onlinePlayer.removeDisease(disease));

        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
    }

    @Test
    void testOnlinePlayerAddDiseaseWithBypass() {
        OnlinePlayer onlinePlayer = testState.createOnlinePlayer();
        DiseaseTestUtil.setBypassPermission(testState, onlinePlayer, true);
        Disease disease = DiseaseTestUtil.mockDisease(testState, "dummy-disease", true);

        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertTrue(onlinePlayer.getDiseases().isEmpty());
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));
    }

}
