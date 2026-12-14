package com.minecraftcitiesnetwork.health.disease;

import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TreatmentDamageAttributionTest {

    @Test
    void instantHarmAmountMatchesMinecraftScaling() {
        Assertions.assertEquals(6.0D, TreatmentDamageAttribution.instantHarmAmount(0));
        Assertions.assertEquals(12.0D, TreatmentDamageAttribution.instantHarmAmount(1));
        Assertions.assertEquals(24.0D, TreatmentDamageAttribution.instantHarmAmount(2));
    }

    @Test
    void recognizesInstantHarmEffects() {
        Assertions.assertTrue(TreatmentDamageAttribution.isInstantHarm(PotionEffectType.INSTANT_DAMAGE));
        Assertions.assertFalse(TreatmentDamageAttribution.isInstantHarm(PotionEffectType.POISON));
    }
}
