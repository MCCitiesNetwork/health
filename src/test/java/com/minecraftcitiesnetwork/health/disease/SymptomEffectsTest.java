package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.DamageAction;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;
import com.minecraftcitiesnetwork.health.disease.model.action.PotionEffectAction;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;
import java.time.Duration;
import java.util.Optional;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/** A symptom's effects while more than one thing causes it, and across a reload and a death. */
class SymptomEffectsTest {

    /** The interval of an action that happens once. */
    private static final int ONCE = -1;

    @RegisterExtension
    private final TestState testState = new TestState();
    private final OnlinePlayer player = this.testState.createOnlinePlayer();
    private int coughs;

    private final Symptom weakness = TestModels.symptom("weakness", new PotionEffectAction(ONCE,
            new PotionData(PotionEffectType.WEAKNESS, Duration.ofMinutes(10), 1, false)));

    /** Counts how often it happens. */
    private final Symptom cough = TestModels.symptom("cough", new Action(20) {
        @Override
        public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
            SymptomEffectsTest.this.coughs++;
        }
    });

    private void register(Symptom symptom) {
        var symptoms = this.testState.diseaseManager().symptomRegistry();
        if (symptoms.getFor(symptom.id()).isEmpty()) {
            symptoms.register(symptom);
        }
    }

    private Disease disease(String id, Symptom symptom) {
        register(symptom);
        Disease disease = TestModels.diseaseWith(id, symptom);
        this.testState.diseaseManager().diseaseRegistry().register(disease);
        return disease;
    }

    private Treatment treatment(Symptom symptom, int seconds) {
        register(symptom);
        Treatment treatment = TestModels.treatment("syrup", symptom, new SideEffectData(symptom.id(),
                Duration.ofSeconds(seconds), null, SideEffectCause.UNAVOIDABLE));
        this.testState.diseaseManager().treatmentRegistry().register(treatment);
        return treatment;
    }

    private void take(Treatment treatment) {
        this.testState.treatmentService().administer(treatment, this.player, this.player);
    }

    private void seconds(int seconds) {
        this.testState.server().getScheduler().performTicks(seconds * 20L);
    }

    private int coughsInTenSeconds() {
        this.coughs = 0;
        seconds(10);
        return this.coughs;
    }

    private boolean isWeak() {
        return this.player.getPlayer().hasPotionEffect(PotionEffectType.WEAKNESS);
    }

    private static Symptom glow(String id, NamedTextColor colour, int priority) {
        return TestModels.symptom(id, new GlowAction(ONCE, colour, priority));
    }

    private Optional<NamedTextColor> glowColour() {
        return GlowAction.activeColour(this.player);
    }

    @Test
    void curingOneDiseaseKeepsASymptomAnotherStillCauses() {
        Disease flu = disease("flu", this.cough);
        Disease cold = disease("cold", this.cough);
        this.player.addDisease(flu);
        this.player.addDisease(cold);

        this.player.removeDisease(flu);
        Assertions.assertEquals(10, coughsInTenSeconds());

        this.player.removeDisease(cold);
        Assertions.assertEquals(0, coughsInTenSeconds());
    }

    @Test
    void aLastingEffectStaysUntilItsLastCauseEnds() {
        this.player.addDisease(disease("flu", this.weakness));
        this.player.addDisease(disease("cold", this.weakness));

        this.player.removeDisease(this.testState.diseaseManager().diseaseRegistry().getFor("flu").orElseThrow());
        Assertions.assertTrue(isWeak());

        this.player.addDisease(disease("plague", this.weakness));
        this.player.removeAllDiseases();
        Assertions.assertFalse(isWeak());
    }

    @Test
    void aSideEffectThatEndsKeepsTheSameSymptomOfADisease() {
        this.player.addDisease(disease("flu", this.cough));
        take(treatment(this.cough, 2));

        seconds(3);

        Assertions.assertEquals(10, coughsInTenSeconds());
    }

    @Test
    void aSecondDoseExtendsASideEffectWithoutDoublingIt() {
        Treatment syrup = treatment(this.cough, 20);
        take(syrup);
        seconds(15);
        take(syrup);

        seconds(6);
        Assertions.assertFalse(this.player.flattenActiveSideEffects().isEmpty(), "ended with the first dose");
        Assertions.assertEquals(10, coughsInTenSeconds());

        seconds(5);
        Assertions.assertTrue(this.player.flattenActiveSideEffects().isEmpty());
        Assertions.assertEquals(0, coughsInTenSeconds());
    }

    @Test
    void theGlowWithTheHighestPriorityWinsWhateverTheOrder() {
        Disease strong = disease("strong", glow("red", NamedTextColor.RED, 5));
        this.player.addDisease(strong);
        this.player.tickEnd();
        Disease weak = disease("weak", glow("blue", NamedTextColor.BLUE, 1));
        this.player.addDisease(weak);
        Assertions.assertEquals(Optional.of(NamedTextColor.RED), glowColour());

        this.player.tickEnd();
        this.player.removeDisease(strong);
        Assertions.assertEquals(Optional.of(NamedTextColor.BLUE), glowColour());

        this.player.removeDisease(weak);
        Assertions.assertEquals(Optional.empty(), glowColour());
    }

    @Test
    void aReloadThatRemovesAnEffectFromItsSymptomEndsIt() {
        this.player.addDisease(disease("shine", glow("symptom", NamedTextColor.RED, 0)));
        this.player.addDisease(disease("flu", this.weakness));
        Assertions.assertTrue(this.player.getPlayer().isGlowing());

        var symptoms = this.testState.diseaseManager().symptomRegistry();
        symptoms.clear();
        symptoms.register(TestModels.symptom("symptom"));
        symptoms.register(TestModels.symptom("weakness"));
        this.player.reload();

        Assertions.assertFalse(this.player.getPlayer().isGlowing());
        Assertions.assertFalse(isWeak());
    }

    @Test
    void aSideEffectReturnsAfterARespawnAndStillEndsOnTime() {
        take(treatment(this.weakness, 10));
        seconds(5);
        this.player.getPlayer().removePotionEffect(PotionEffectType.WEAKNESS);

        this.player.restoreAfterRespawn();
        Assertions.assertTrue(isWeak());

        seconds(6);
        Assertions.assertFalse(isWeak());
    }

    private Symptom weaknessFor(int seconds) {
        return TestModels.symptom("brief-weakness", new PotionEffectAction(ONCE,
                new PotionData(PotionEffectType.WEAKNESS, Duration.ofSeconds(seconds), 1, false)));
    }

    @Test
    void aRespawnGivesBackOnlyTheTimeAnEffectHadLeft() {
        take(treatment(weaknessFor(10), 60));
        seconds(4);
        this.player.getPlayer().removePotionEffect(PotionEffectType.WEAKNESS);

        this.player.restoreAfterRespawn();

        Assertions.assertEquals(6 * 20, this.player.getPlayer().getPotionEffect(PotionEffectType.WEAKNESS)
                .getDuration());
    }

    @Test
    void aRespawnDoesNotRestartAnEffectThatHadRunOut() {
        take(treatment(weaknessFor(2), 60));
        seconds(5);
        this.player.getPlayer().removePotionEffect(PotionEffectType.WEAKNESS);

        this.player.restoreAfterRespawn();

        Assertions.assertFalse(isWeak());
    }

    @Test
    void aRespawnDoesNotRepeatDamageDealtOnce() {
        take(treatment(TestModels.symptom("burn", new DamageAction(ONCE, 2)), 10));
        double health = this.player.getPlayer().getHealth();

        this.player.restoreAfterRespawn();

        Assertions.assertEquals(health, this.player.getPlayer().getHealth());
    }
}
