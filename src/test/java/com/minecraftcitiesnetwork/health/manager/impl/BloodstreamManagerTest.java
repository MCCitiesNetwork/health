package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;
import java.util.UUID;

class BloodstreamManagerTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private final BloodstreamManager manager = new BloodstreamManager(this.testState.playerManager(),
            this.testState.diseaseManager(), this.testState.pluginConfiguration());
    private final PlayerData playerData = new PlayerData(UUID.randomUUID());

    /** Loads the treatments as only {@code syrup}, then decays a blood level of a treatment not among them. */
    private int levelOfAnUnknownTreatmentAfterDecay(boolean treatmentsComplete) {
        this.testState.diseaseManager().apply(new LoadedModels(
                new LoadedModels.Category<>(List.of(), true),
                new LoadedModels.Category<>(List.of(), true),
                new LoadedModels.Category<>(List.of(TestModels.treatment("syrup")), treatmentsComplete),
                new LoadedModels.Category<>(List.of(), true)));
        this.playerData.setBloodstreamLevel("morphine", 10);

        this.manager.decay(this.playerData);

        return this.playerData.bloodstreamLevel("morphine");
    }

    @Test
    void aTreatmentWhoseFileFailedToLoadKeepsItsBloodLevel() {
        Assertions.assertEquals(10, levelOfAnUnknownTreatmentAfterDecay(false));
    }

    @Test
    void aTreatmentRemovedFromTheFilesLosesItsBloodLevel() {
        Assertions.assertEquals(0, levelOfAnUnknownTreatmentAfterDecay(true));
    }
}
