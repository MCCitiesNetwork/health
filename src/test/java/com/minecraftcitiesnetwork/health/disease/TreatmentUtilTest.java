package com.minecraftcitiesnetwork.health.disease;

import io.papermc.paper.util.Tick;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import java.time.Duration;
import java.util.List;

class TreatmentUtilTest {

    private static final String SYMPTOM_ID = "test-bleeding";
    private static final String TREATMENT_ID = "test-iv-fluids";
    private static final Duration SIDE_EFFECT_DURATION = Duration.ofSeconds(1);

    private TestState testState;

    @BeforeEach
    void init() {
        this.testState = new TestState();
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
        this.testState = null;
    }

    @Test
    void sideEffectExpiresAfterConfiguredDuration() {
        OnlinePlayer onlinePlayer = setupAndApplySideEffect();
        Assertions.assertFalse(onlinePlayer.flattenActiveSideEffects().isEmpty());

        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) + 1);

        Assertions.assertTrue(onlinePlayer.flattenActiveSideEffects().isEmpty());
    }

    @Test
    void sideEffectExpiresAfterReloadReschedulesRemoval() {
        OnlinePlayer onlinePlayer = setupAndApplySideEffect();
        onlinePlayer.reload();

        Assertions.assertFalse(onlinePlayer.flattenActiveSideEffects().isEmpty());

        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) + 1);

        Assertions.assertTrue(onlinePlayer.flattenActiveSideEffects().isEmpty());
    }

    @Test
    void sideEffectExpiresAfterRegistryReloadWithNewSymptomInstance() {
        OnlinePlayer onlinePlayer = setupAndApplySideEffect();

        var symptomRegistry = this.testState.diseaseManager().symptomRegistry();
        SymptomModelData data = symptomModelData();
        symptomRegistry.clear();
        symptomRegistry.register(new Symptom(data));

        onlinePlayer.reload();
        Assertions.assertFalse(onlinePlayer.flattenActiveSideEffects().isEmpty());

        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) + 1);

        Assertions.assertTrue(onlinePlayer.flattenActiveSideEffects().isEmpty());
    }

    private OnlinePlayer setupAndApplySideEffect() {
        var diseaseManager = this.testState.diseaseManager();
        var symptomRegistry = diseaseManager.symptomRegistry();
        var treatmentRegistry = diseaseManager.treatmentRegistry();

        Symptom symptom = new Symptom(symptomModelData());
        symptomRegistry.register(symptom);

        ItemTreatment treatment = new ItemTreatment(
                diseaseManager.diseaseRegistry(),
                treatmentModelData()
        );
        treatmentRegistry.register(treatment);

        OnlinePlayer onlinePlayer = this.testState.createOnlinePlayer();
        onlinePlayer.addTreatment(treatment);
        diseaseManager.treatmentUtil().applySideEffects(onlinePlayer, treatment, false, onlinePlayer);
        return onlinePlayer;
    }

    private static SymptomModelData symptomModelData() {
        return new SymptomModelData(
                SYMPTOM_ID,
                Component.text("Bleeding"),
                Component.text("You are bleeding!"),
                List.of(),
                List.of()
        );
    }

    private static ItemTreatmentModelData treatmentModelData() {
        return new ItemTreatmentModelData(
                TREATMENT_ID,
                Component.text("IV Fluids"),
                "health:iv-fluids",
                List.of(),
                List.of(new SideEffectData(SYMPTOM_ID, SIDE_EFFECT_DURATION, 0, SideEffectCause.UNAVOIDABLE)),
                List.of(),
                false,
                true,
                null,
                null,
                false,
                null
        );
    }

    private static long ticksFor(Duration duration) {
        return Tick.tick().fromDuration(duration);
    }
}
