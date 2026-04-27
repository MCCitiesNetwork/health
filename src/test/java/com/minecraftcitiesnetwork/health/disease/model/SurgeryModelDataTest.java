package com.minecraftcitiesnetwork.health.disease.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.minecraftcitiesnetwork.health.DummyData;
import com.minecraftcitiesnetwork.health.surgery.SurgerySeverity;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

class SurgeryModelDataTest {

    private static final TypeSerializerCollection SERIALIZERS = Serializers.createDefaults();

    @Test
    void loadsBundledAppendectomyResource() throws Exception {
        SurgeryModelData data;
        try (InputStream stream = SurgeryModelDataTest.class
                .getResourceAsStream("/surgeries/appendectomy.yml")) {
            Assertions.assertNotNull(stream, "/surgeries/appendectomy.yml not on test classpath");
            YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                    .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                    .source(() -> new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
                    .build();
            data = loader.load().get(SurgeryModelData.class);
        }
        Assertions.assertNotNull(data);
        Assertions.assertEquals("appendectomy", data.id());

        // Procedure header
        SurgeryProcedure procedure = data.surgery();
        Assertions.assertTrue(procedure.requiresBasinProximity());
        Assertions.assertEquals(3.0D, procedure.maxDistanceBlocks());
        Assertions.assertEquals(Duration.ofMinutes(2), procedure.maxProcedureWindow());
        Assertions.assertEquals(Duration.ofSeconds(30), procedure.staleBasinThreshold());
        Assertions.assertEquals(4, procedure.steps().size());

        // First step
        SurgeryStep first = procedure.steps().get(0);
        Assertions.assertEquals("anesthesia_syringe", first.nexoId());
        Assertions.assertEquals(Duration.ofSeconds(10), first.windowDuration());
        Assertions.assertNotNull(first.instruction());
        Assertions.assertEquals(1, first.onSuccessSideEffects().size());
        Assertions.assertEquals(1, first.onFailureSideEffects().size());

        // Interruption rules — verify polymorphic deserialization
        Assertions.assertEquals(5, procedure.interruptionRules().size());
        long movement = procedure.interruptionRules().stream()
                .filter(MovementInterruptionRule.class::isInstance).count();
        long damage = procedure.interruptionRules().stream()
                .filter(DamageInterruptionRule.class::isInstance).count();
        long lethal = procedure.interruptionRules().stream()
                .filter(LethalDamageInterruptionRule.class::isInstance).count();
        Assertions.assertEquals(2, movement);
        Assertions.assertEquals(2, damage);
        Assertions.assertEquals(1, lethal);

        // Critical entry should carry lockout
        SurgeryInterruptionRule critical = procedure.interruptionRules().stream()
                .filter(rule -> rule.consequence().severity() == SurgerySeverity.CRITICAL)
                .findFirst().orElseThrow();
        Assertions.assertInstanceOf(LethalDamageInterruptionRule.class, critical);
        Assertions.assertEquals(Duration.ofMinutes(5), critical.consequence().lockoutDuration());
        Assertions.assertTrue(critical.consequence().abort());
    }

    @Test
    void dummySurgeryDataRoundTripsThroughSerializers() throws Exception {
        SurgeryModelData original = DummyData.generateSurgeryData();
        StringWriter writer = new StringWriter();
        YamlConfigurationLoader writeLoader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .sink(() -> new BufferedWriter(writer))
                .build();
        CommentedConfigurationNode root = CommentedConfigurationNode.root(writeLoader.defaultOptions());
        root.set(SurgeryModelData.class, original);
        writeLoader.save(root);

        YamlConfigurationLoader readLoader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .source(() -> new BufferedReader(new StringReader(writer.toString())))
                .build();
        SurgeryModelData round = readLoader.load().get(SurgeryModelData.class);

        Assertions.assertNotNull(round);
        Assertions.assertEquals(original.id(), round.id());
        Assertions.assertEquals(original.surgery().steps().size(), round.surgery().steps().size());
        Assertions.assertEquals(original.surgery().interruptionRules().size(),
                round.surgery().interruptionRules().size());
        Assertions.assertEquals(original.surgery().interruptionRules().stream()
                        .filter(LethalDamageInterruptionRule.class::isInstance).count(),
                round.surgery().interruptionRules().stream()
                        .filter(LethalDamageInterruptionRule.class::isInstance).count());
    }
}
