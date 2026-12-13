package com.minecraftcitiesnetwork.health.disease;

import io.papermc.paper.util.Tick;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import java.time.Duration;

class TreatmentSideEffectTest {

    private static final String SYMPTOM_ID = "test-bleeding";
    private static final Duration SIDE_EFFECT_DURATION = Duration.ofSeconds(1);

    @RegisterExtension
    private final TestState testState = new TestState();
    private Treatment treatment;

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
        symptomRegistry.clear();
        symptomRegistry.register(TestModels.symptom(SYMPTOM_ID));

        onlinePlayer.reload();
        Assertions.assertFalse(onlinePlayer.flattenActiveSideEffects().isEmpty());

        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) + 1);

        Assertions.assertTrue(onlinePlayer.flattenActiveSideEffects().isEmpty());
    }

    @Test
    void clearingASideEffectAlsoStopsItsTimer() {
        OnlinePlayer onlinePlayer = setupAndApplySideEffect();
        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) / 2);
        onlinePlayer.removeAllTreatments();
        this.testState.treatmentService().administer(this.treatment, onlinePlayer, onlinePlayer);

        // The first one would have ended by now.
        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) * 3 / 4);
        Assertions.assertFalse(onlinePlayer.flattenActiveSideEffects().isEmpty());

        this.testState.server().getScheduler().performTicks(ticksFor(SIDE_EFFECT_DURATION) / 2);
        Assertions.assertTrue(onlinePlayer.flattenActiveSideEffects().isEmpty());
    }

    private OnlinePlayer setupAndApplySideEffect() {
        Symptom symptom = TestModels.symptom(SYMPTOM_ID);
        this.testState.diseaseManager().symptomRegistry().register(symptom);
        this.treatment = TestModels.treatment("test-iv-fluids", symptom,
                new SideEffectData(SYMPTOM_ID, SIDE_EFFECT_DURATION, null, SideEffectCause.UNAVOIDABLE));
        this.testState.diseaseManager().treatmentRegistry().register(this.treatment);

        OnlinePlayer onlinePlayer = this.testState.createOnlinePlayer();
        this.testState.treatmentService().administer(this.treatment, onlinePlayer, onlinePlayer);
        return onlinePlayer;
    }

    private static long ticksFor(Duration duration) {
        return Tick.tick().fromDuration(duration);
    }
}
