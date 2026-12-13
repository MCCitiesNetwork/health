package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.model.TreatmentModelData;

import java.util.List;

/**
 * Covers the lethal overdose. The damage type and magnitude are what keep an overdose from
 * destroying the victim's armour — vanilla scales armour durability loss with the damage dealt,
 * and only spares it entirely for damage types tagged {@code bypasses_armor}.
 *
 * <p>These assert {@link TreatmentService#overdoseSource} and {@link TreatmentService#overdoseDamage}
 * rather than driving a full overdose, because MockBukkit 4.3.1 does not implement
 * {@code LivingEntity#damage(double, DamageSource)} and aborts any test that reaches it. What that
 * damage call then does on a real server — armour durability, the death message, which event the
 * server raises — is out of reach here and needs an in-game check.
 */
class OverdoseTest {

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
    void overdoseUsesADamageTypeThatSparesArmour() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();

        Assertions.assertEquals(DamageType.GENERIC_KILL,
                TreatmentService.overdoseSource(victim, victim).getDamageType());
    }

    @Test
    void overdoseAdministeredByAnotherPlayerIsAttributedToThem() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        OnlinePlayer applicator = this.testState.createOnlinePlayer();

        DamageSource source = TreatmentService.overdoseSource(victim, applicator);

        Assertions.assertEquals(applicator.getPlayer(), source.getCausingEntity());
        // Combat trackers listen for EntityDamageByEntityEvent, which the server only raises when
        // the source has a direct entity — a causing entity alone leaves them blind to the kill.
        Assertions.assertEquals(applicator.getPlayer(), source.getDirectEntity());
    }

    @Test
    void selfInflictedOverdoseIsAttributedToNobody() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();

        DamageSource source = TreatmentService.overdoseSource(victim, victim);

        // Naming the victim as their own damager is what confused combat plugins before.
        Assertions.assertNull(source.getCausingEntity());
        Assertions.assertNull(source.getDirectEntity());
    }

    @Test
    void overdoseDealsOnlyAsMuchDamageAsIsLethal() {
        Player player = this.testState.createOnlinePlayer().getPlayer();
        player.setHealth(20.0D);
        player.setAbsorptionAmount(4.0D);

        // Armour durability loss scales with the damage dealt, so an arbitrarily large value would
        // shred the victim's gear even though the kill itself no longer needs one.
        Assertions.assertEquals(24.0D, TreatmentService.overdoseDamage(player));
    }

    @Test
    void overdoseIsStillLethalWithoutHealthLeftToTake() {
        Player player = this.testState.createOnlinePlayer().getPlayer();
        player.setHealth(0.0D);

        Assertions.assertEquals(1.0D, TreatmentService.overdoseDamage(player),
                "a zero-health victim must still be dealt damage, not a no-op zero");
    }

    @Test
    void doseBelowTheThresholdDoesNotKill() {
        OnlinePlayer victim = this.testState.createOnlinePlayer();
        double startingHealth = victim.getPlayer().getHealth();

        this.testState.treatmentService().administer(registerTreatment(DOSE_UNITS * 3), victim, victim);

        Assertions.assertEquals(startingHealth, victim.getPlayer().getHealth());
        Assertions.assertNull(victim.getPlayer().getLastDamageCause());
    }

    private Treatment registerTreatment(int bonkUnits) {
        Treatment treatment = new Treatment(
                this.testState.diseaseManager().diseaseRegistry(),
                new TreatmentModelData(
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
                        false,
                        null));
        this.testState.diseaseManager().treatmentRegistry().register(treatment);
        return treatment;
    }
}
