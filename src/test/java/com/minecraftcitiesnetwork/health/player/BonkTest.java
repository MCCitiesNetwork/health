package com.minecraftcitiesnetwork.health.player;

import net.kyori.adventure.text.Component;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;

import java.util.List;

/**
 * Covers the lethal overdose. The damage type and magnitude are what keep an overdose from
 * destroying the victim's armour — vanilla scales armour durability loss with the damage dealt,
 * and only spares it entirely for damage types tagged {@code bypasses_armor}.
 */
class BonkTest {

    private static final String TREATMENT_ID = "test-morphine";

    /** One dose is worth {@code disease.bloodstream-dose-units}, which defaults to 10. */
    private static final int DOSE_UNITS = 10;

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
    void overdoseKillsTheVictim() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        victim.applyTreatment(bonkAfterOneDose(), victim);

        Assertions.assertEquals(0.0D, victim.getPlayer().getHealth());
    }

    @Test
    void overdoseUsesADamageTypeThatSparesArmour() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        victim.applyTreatment(bonkAfterOneDose(), victim);

        Assertions.assertEquals(DamageType.GENERIC_KILL, damageSourceOf(victim).getDamageType());
    }

    @Test
    void overdoseDealsOnlyAsMuchDamageAsIsLethal() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        Player player = victim.getPlayer();
        player.setHealth(20.0D);
        player.setAbsorptionAmount(4.0D);

        victim.applyTreatment(bonkAfterOneDose(), victim);

        // Armour durability loss scales with the damage dealt, so an arbitrarily large value would
        // shred the victim's gear even though the kill itself no longer needs one.
        Assertions.assertEquals(24.0D, lastDamageOf(victim).getDamage());
    }

    @Test
    void overdoseIsStillLethalWithoutHealthLeftToTake() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        victim.getPlayer().setHealth(0.0D);

        victim.applyTreatment(bonkAfterOneDose(), victim);

        Assertions.assertTrue(lastDamageOf(victim).getDamage() >= 1.0D,
                "a zero-health victim must still be dealt damage, not a no-op zero");
    }

    @Test
    void overdoseAdministeredByAnotherPlayerNamesThem() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        OnlinePlayer applicator = this.testState.createOnlinePlayer();

        victim.applyTreatment(bonkAfterOneDose(), applicator);

        Assertions.assertEquals(applicator.getPlayer(), damageSourceOf(victim).getCausingEntity());
    }

    @Test
    void selfInflictedOverdoseNamesNobody() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();

        victim.applyTreatment(bonkAfterOneDose(), victim);

        // Attributing the victim as their own damager confuses combat plugins.
        Assertions.assertNull(damageSourceOf(victim).getCausingEntity());
    }

    @Test
    void doseBelowTheThresholdDoesNotKill() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        double startingHealth = victim.getPlayer().getHealth();

        victim.applyTreatment(registerTreatment(DOSE_UNITS * 3), victim);

        Assertions.assertEquals(startingHealth, victim.getPlayer().getHealth());
        Assertions.assertNull(victim.getPlayer().getLastDamageCause());
    }

    @Test
    void thresholdIsReachedByAccumulatingDoses() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        ItemTreatment treatment = registerTreatment(DOSE_UNITS * 3);

        victim.applyTreatment(treatment, victim);
        victim.applyTreatment(treatment, victim);
        Assertions.assertNotEquals(0.0D, victim.getPlayer().getHealth());

        victim.applyTreatment(treatment, victim);
        Assertions.assertEquals(0.0D, victim.getPlayer().getHealth());
    }

    /** A treatment whose bonk threshold is reached by a single dose. */
    private ItemTreatment bonkAfterOneDose() {
        return registerTreatment(DOSE_UNITS);
    }

    private ItemTreatment registerTreatment(int bonkUnits) {
        ItemTreatment treatment = new ItemTreatment(
                this.testState.diseaseManager().diseaseRegistry(),
                new ItemTreatmentModelData(
                        TREATMENT_ID,
                        Component.text("Morphine"),
                        "health:morphine",
                        List.of(),
                        List.of(),
                        List.of(),
                        true,
                        true,
                        // A reduction multiplier is what puts the treatment in the bloodstream at
                        // all; without one there is no dose to overdose on.
                        0.5D,
                        bonkUnits,
                        null,
                        null));
        this.testState.diseaseManager().treatmentRegistry().register(treatment);
        return treatment;
    }

    private static EntityDamageEvent lastDamageOf(OnlinePlayer player) {
        EntityDamageEvent event = player.getPlayer().getLastDamageCause();
        Assertions.assertNotNull(event, "expected the overdose to have damaged the player");
        return event;
    }

    private static DamageSource damageSourceOf(OnlinePlayer player) {
        return lastDamageOf(player).getDamageSource();
    }
}
