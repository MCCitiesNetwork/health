package com.minecraftcitiesnetwork.health.player;

import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class OnlinePlayerTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private final OnlinePlayer player = this.testState.createOnlinePlayer();
    private final Disease flu = TestModels.disease("flu");
    private final Vaccine fluShot = TestModels.vaccine("flu-shot", this.flu);
    private final Vaccine otherShot = TestModels.vaccine("other-shot");

    @BeforeEach
    void registerModels() {
        this.testState.diseaseManager().diseaseRegistry().register(this.flu);
        this.testState.diseaseManager().vaccineRegistry().register(this.fluShot);
        this.testState.diseaseManager().vaccineRegistry().register(this.otherShot);
    }

    private void setBypass(boolean held) {
        this.player.getPlayer().addAttachment(this.testState.plugin(), Permissions.BYPASS_PERMISSION, held);
    }

    @Test
    void aDiseaseIsHeldOnceUntilRemoved() {
        Assertions.assertFalse(this.player.removeDisease(this.flu));

        this.player.addDisease(this.flu);
        this.player.addDisease(this.flu);

        Assertions.assertTrue(this.player.isInfected(this.flu));
        Assertions.assertEquals(List.of(this.flu), this.player.getDiseases());

        Assertions.assertTrue(this.player.removeDisease(this.flu));
        Assertions.assertFalse(this.player.isInfected(this.flu));
        Assertions.assertTrue(this.player.getDiseases().isEmpty());
    }

    @Test
    void diseasesAndVaccinesSurviveAReload() {
        this.player.addDisease(this.flu);
        this.player.addVaccine(this.otherShot);

        this.player.reload();

        Assertions.assertTrue(this.player.isInfected(this.flu));
        Assertions.assertEquals(List.of(this.otherShot), this.player.getVaccines());
    }

    @Test
    void aVaccineProtectsOnlyFromItsOwnDiseases() {
        this.player.addVaccine(this.otherShot);
        Assertions.assertTrue(this.player.isVulnerableTo(this.flu));

        this.player.addVaccine(this.fluShot);
        Assertions.assertFalse(this.player.isVulnerableTo(this.flu));

        this.player.addDisease(this.flu);
        Assertions.assertFalse(this.player.isInfected(this.flu));
    }

    @Test
    void theBypassPermissionProtectsFromEverything() {
        setBypass(false);
        Assertions.assertTrue(this.player.isVulnerableTo(this.flu));

        setBypass(true);
        Assertions.assertFalse(this.player.isVulnerableTo(this.flu));

        this.player.addDisease(this.flu);
        Assertions.assertFalse(this.player.isInfected(this.flu));
    }

    @Test
    void aVaccineProtectsOnlyAtItsRate() {
        Vaccine useless = TestModels.vaccine("useless", 0, this.flu);
        this.testState.diseaseManager().vaccineRegistry().register(useless);
        this.player.addVaccine(useless);

        Assertions.assertTrue(this.player.addDisease(this.flu));
    }
}
