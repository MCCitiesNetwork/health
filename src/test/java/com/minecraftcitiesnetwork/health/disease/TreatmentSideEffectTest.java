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

    private OnlinePlayer setupAndApplySideEffect() {
        this.testState.diseaseManager().symptomRegistry().register(TestModels.symptom(SYMPTOM_ID));
        Treatment treatment = TestModels.treatment("test-iv-fluids",
                new SideEffectData(SYMPTOM_ID, SIDE_EFFECT_DURATION, null, SideEffectCause.UNAVOIDABLE));
        this.testState.diseaseManager().treatmentRegistry().register(treatment);

        OnlinePlayer onlinePlayer = this.testState.createOnlinePlayer();
        this.testState.treatmentService().administer(treatment, onlinePlayer, onlinePlayer);
        return onlinePlayer;
    }

    private static long ticksFor(Duration duration) {
        return Tick.tick().fromDuration(duration);
    }
}
