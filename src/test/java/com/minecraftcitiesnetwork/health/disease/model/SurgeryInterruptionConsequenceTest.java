package com.minecraftcitiesnetwork.health.disease.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.minecraftcitiesnetwork.health.surgery.SurgerySeverity;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import java.io.BufferedReader;
import java.io.StringReader;
import java.time.Duration;
import java.util.List;

class SurgeryInterruptionConsequenceTest {

    private static final TypeSerializerCollection SERIALIZERS = Serializers.createDefaults();

    @Test
    void deserializesAllFields() throws Exception {
        SurgeryInterruptionConsequence consequence = read("""
                severity: CRITICAL
                success-chance-multiplier: 0.5
                abort: true
                reset-progress: true
                lockout-duration: 5m
                """);
        Assertions.assertEquals(SurgerySeverity.CRITICAL, consequence.severity());
        Assertions.assertEquals(0.5D, consequence.successChanceMultiplier());
        Assertions.assertTrue(consequence.abort());
        Assertions.assertTrue(consequence.resetProgress());
        Assertions.assertEquals(Duration.ofMinutes(5), consequence.lockoutDuration());
        Assertions.assertEquals(List.of(), consequence.sideEffects());
    }

    @Test
    void rejectsMissingSeverity() {
        Assertions.assertThrows(SerializationException.class, () -> read("""
                abort: true
                """));
    }

    @Test
    void coercesNonPositiveMultiplierToOne() throws Exception {
        SurgeryInterruptionConsequence zero = read("""
                severity: MINOR
                success-chance-multiplier: 0.0
                """);
        Assertions.assertEquals(1.0D, zero.successChanceMultiplier());

        SurgeryInterruptionConsequence negative = read("""
                severity: MINOR
                success-chance-multiplier: -0.5
                """);
        Assertions.assertEquals(1.0D, negative.successChanceMultiplier());
    }

    @Test
    void defaultsSideEffectsToEmptyImmutableList() throws Exception {
        SurgeryInterruptionConsequence consequence = read("""
                severity: MINOR
                """);
        Assertions.assertTrue(consequence.sideEffects().isEmpty());
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> consequence.sideEffects().add(null));
    }

    @Test
    void defaultsAbortAndResetProgressToFalseWhenAbsent() throws Exception {
        SurgeryInterruptionConsequence consequence = read("""
                severity: MINOR
                """);
        Assertions.assertFalse(consequence.abort());
        Assertions.assertFalse(consequence.resetProgress());
        Assertions.assertNull(consequence.lockoutDuration());
    }

    private static SurgeryInterruptionConsequence read(String yaml) throws Exception {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .source(() -> new BufferedReader(new StringReader(yaml)))
                .build();
        return loader.load().get(SurgeryInterruptionConsequence.class);
    }
}
