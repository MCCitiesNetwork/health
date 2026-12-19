package com.minecraftcitiesnetwork.health.utils.model;

import java.time.Duration;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

@ExtendWith(MockBukkitExtension.class)
class PotionDataTest {

    @Test
    void anAmplifierBelowOneIsLevelOne() {
        Assertions.assertEquals(1, withAmplifier(0).amplifier());
        Assertions.assertEquals(2, withAmplifier(2).amplifier());
    }

    private static PotionData withAmplifier(int amplifier) {
        return new PotionData(PotionEffectType.INSTANT_DAMAGE, Duration.ofSeconds(1), amplifier, false);
    }
}
