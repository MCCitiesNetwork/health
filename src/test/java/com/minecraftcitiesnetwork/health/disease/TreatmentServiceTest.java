package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.configuration.DiseaseSettings;
import com.minecraftcitiesnetwork.health.configuration.PluginRootConfig;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TreatmentServiceTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private final OnlinePlayer medic = this.testState.createOnlinePlayer();
    private final OnlinePlayer patient = this.testState.createOnlinePlayer();
    private final Disease flu = TestModels.disease("flu");
    private final Disease sepsis = TestModels.disease("sepsis");
    private final Symptom rash = TestModels.symptom("rash");

    @BeforeEach
    void init() {
        this.testState.diseaseManager().diseaseRegistry().register(this.flu);
        this.testState.diseaseManager().diseaseRegistry().register(this.sepsis);
        this.testState.diseaseManager().symptomRegistry().register(this.rash);
        PluginRootConfig root = this.testState.pluginConfiguration().root();
        DiseaseSettings disease = root.disease();
        this.testState.pluginConfiguration().apply(new PluginRootConfig(root.scope(), root.placeholders(),
                root.temperature(), new DiseaseSettings(disease.washBasinEffective(), this.sepsis.id(),
                disease.bloodstreamReductionInterval(), disease.bloodstreamDoseUnits(),
                disease.bloodTestDisplayDivisor())));
    }

    private boolean infectsAfterWashing(Duration ago) {
        this.testState.handWashes().washed(this.medic.getPlayer().getUniqueId(), Instant.now().minus(ago));
        return infects();
    }

    private boolean infects() {
        this.testState.treatmentService().administer(TestModels.treatment("syrup"), this.medic, this.patient);
        return this.patient.removeDisease(this.sepsis);
    }

    @Test
    void onlyWashedHandsKeepTheGeneralInfectionFromThePatient() {
        Duration effective = this.testState.pluginConfiguration().root().disease().washBasinEffective();

        Assertions.assertTrue(infects());
        Assertions.assertFalse(infectsAfterWashing(Duration.ZERO));
        Assertions.assertTrue(infectsAfterWashing(effective.plusSeconds(1)));
    }

    @Test
    void washedHandsStayWashedThroughAReload() {
        this.testState.handWashes().washed(this.medic.getPlayer().getUniqueId(), Instant.now());

        this.medic.reload();

        Assertions.assertFalse(infects());
    }

    private boolean causesRash(double chance, boolean hasFlu) {
        Treatment syrup = TestModels.treatment("syrup", this.rash,
                new SideEffectData("rash", Duration.ofSeconds(5), chance, SideEffectCause.MISDIAGNOSIS), this.flu);
        this.testState.diseaseManager().treatmentRegistry().clear();
        this.testState.diseaseManager().treatmentRegistry().register(syrup);
        if (hasFlu) {
            this.patient.addDisease(this.flu);
        }
        this.testState.treatmentService().administer(syrup, this.medic, this.patient);
        boolean caused = !this.patient.flattenActiveSideEffects().isEmpty();
        this.patient.removeAllTreatments();
        return caused;
    }

    @Test
    void aMisdiagnosisCausesItsSideEffectByItsChanceAndACureNever() {
        Assertions.assertTrue(causesRash(100, false));
        Assertions.assertFalse(causesRash(0, false));
        Assertions.assertFalse(causesRash(100, true));
    }
}
