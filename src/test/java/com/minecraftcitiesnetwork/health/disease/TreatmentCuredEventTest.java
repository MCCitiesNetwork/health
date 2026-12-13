package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TreatmentCuredEventTest {

    private static final String TREATMENT_ID = "test-decongestant";

    private final List<TreatmentCuredEvent> events = new ArrayList<>();
    @RegisterExtension
    private final TestState testState = new TestState();
    private Treatment treatment;
    private Disease disease;

    @BeforeEach
    void init() {
        this.disease = TestModels.disease("test-cold");
        this.testState.diseaseManager().diseaseRegistry().register(this.disease);
        this.treatment = TestModels.treatment(TREATMENT_ID, this.disease);
        this.testState.server().getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onCured(TreatmentCuredEvent event) {
                TreatmentCuredEventTest.this.events.add(event);
            }
        }, this.testState.plugin());
    }

    @Test
    void aCureFiresOneEventNamingTreaterPatientAndTreatment() {
        OnlinePlayer doctor = this.testState.createOnlinePlayer();
        OnlinePlayer patient = this.testState.createOnlinePlayer();
        patient.addDisease(this.disease);

        this.testState.treatmentService().administer(this.treatment, doctor, patient);

        Assertions.assertEquals(1, this.events.size());
        TreatmentCuredEvent event = this.events.getFirst();
        Assertions.assertEquals(doctor.getPlayer(), event.getTreater());
        Assertions.assertEquals(patient.getPlayer(), event.getPatient());
        Assertions.assertEquals(TREATMENT_ID, event.getTreatmentId());
    }

    @Test
    void aMisdiagnosisFiresNoEvent() {
        OnlinePlayer doctor = this.testState.createOnlinePlayer();
        OnlinePlayer patient = this.testState.createOnlinePlayer();

        this.testState.treatmentService().administer(this.treatment, doctor, patient);

        Assertions.assertTrue(this.events.isEmpty());
    }
}
