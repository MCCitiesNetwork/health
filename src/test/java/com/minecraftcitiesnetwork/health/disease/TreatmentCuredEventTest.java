package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TreatmentCuredEventTest {

    private static final String DISEASE_ID = "test-cold";
    private static final String TREATMENT_ID = "test-decongestant";

    private final List<TreatmentCuredEvent> events = new ArrayList<>();
    private TestState testState;
    private ItemTreatment treatment;
    private Disease disease;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        var diseaseManager = this.testState.diseaseManager();
        this.disease = this.testState.createDisease(DISEASE_ID, new InfectionData(100, null, List.of()));
        diseaseManager.diseaseRegistry().register(this.disease);
        this.treatment = new ItemTreatment(diseaseManager.diseaseRegistry(), new ItemTreatmentModelData(
                TREATMENT_ID, Component.text("Decongestant"), "health:decongestant", List.of(DISEASE_ID),
                List.of(), List.of(), false, true, null, null, false, null));
        this.testState.server().getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onCured(TreatmentCuredEvent event) {
                TreatmentCuredEventTest.this.events.add(event);
            }
        }, this.testState.plugin());
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void aCureFiresOneEventNamingTreaterPatientAndTreatment() {
        OnlinePlayer doctor = this.testState.createOnlinePlayer();
        OnlinePlayer patient = this.testState.createOnlinePlayer();
        patient.addDisease(this.disease);

        this.testState.diseaseManager().treatmentUtil().applyTreatment(doctor, patient, this.treatment);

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

        this.testState.diseaseManager().treatmentUtil().applyTreatment(doctor, patient, this.treatment);

        Assertions.assertTrue(this.events.isEmpty());
    }
}
