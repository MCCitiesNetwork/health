package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.util.List;
import org.bukkit.event.Event;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TreatmentCuredEventTest {

    private static final String TREATMENT_ID = "test-decongestant";

    @RegisterExtension
    private final TestState testState = new TestState();
    private Treatment treatment;
    private Disease disease;

    @BeforeEach
    void init() {
        this.disease = TestModels.disease("test-cold");
        this.testState.diseaseManager().diseaseRegistry().register(this.disease);
        this.treatment = TestModels.treatment(TREATMENT_ID, this.disease);
    }

    @Test
    void aCureFiresOneEventNamingTreaterPatientAndTreatment() {
        OnlinePlayer doctor = this.testState.createOnlinePlayer();
        OnlinePlayer patient = this.testState.createOnlinePlayer();
        patient.addDisease(this.disease);

        this.testState.treatmentService().administer(this.treatment, doctor, patient);

        List<Event> events = this.testState.server().getPluginManager().getFiredEvents()
                .filter(TreatmentCuredEvent.class::isInstance).toList();
        Assertions.assertEquals(1, events.size());
        TreatmentCuredEvent event = (TreatmentCuredEvent) events.getFirst();
        Assertions.assertEquals(doctor.getPlayer(), event.getTreater());
        Assertions.assertEquals(patient.getPlayer(), event.getPatient());
        Assertions.assertEquals(TREATMENT_ID, event.getTreatmentId());
    }

    @Test
    void aMisdiagnosisFiresNoEvent() {
        OnlinePlayer doctor = this.testState.createOnlinePlayer();
        OnlinePlayer patient = this.testState.createOnlinePlayer();

        this.testState.treatmentService().administer(this.treatment, doctor, patient);

        this.testState.server().getPluginManager().assertEventNotFired(TreatmentCuredEvent.class);
    }
}
