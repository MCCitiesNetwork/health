package com.minecraftcitiesnetwork.health.disease.model.serializer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.minecraftcitiesnetwork.health.disease.model.DamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.LethalDamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.MovementInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionConsequence;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRuleType;
import com.minecraftcitiesnetwork.health.surgery.SurgerySeverity;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Duration;
import java.util.List;

class SurgeryInterruptionRuleSerializerTest {

    private static final TypeSerializerCollection SERIALIZERS = Serializers.createDefaults();

    @Test
    void deserializesMovementRule() throws Exception {
        SurgeryInterruptionRule rule = readRule("""
                type: MOVEMENT
                distance-threshold: 3.5
                consequence:
                  severity: MINOR
                  success-chance-multiplier: 0.85
                """);
        Assertions.assertInstanceOf(MovementInterruptionRule.class, rule);
        Assertions.assertEquals(SurgeryInterruptionRuleType.MOVEMENT, rule.type());
        Assertions.assertEquals(3.5D, ((MovementInterruptionRule) rule).distanceThreshold());
        Assertions.assertEquals(SurgerySeverity.MINOR, rule.consequence().severity());
        Assertions.assertEquals(0.85D, rule.consequence().successChanceMultiplier());
    }

    @Test
    void deserializesDamageRule() throws Exception {
        SurgeryInterruptionRule rule = readRule("""
                type: DAMAGE
                hp-threshold: 4.0
                consequence:
                  severity: MAJOR
                  abort: true
                  reset-progress: true
                """);
        Assertions.assertInstanceOf(DamageInterruptionRule.class, rule);
        Assertions.assertEquals(SurgeryInterruptionRuleType.DAMAGE, rule.type());
        Assertions.assertEquals(4.0D, ((DamageInterruptionRule) rule).hpThreshold());
        Assertions.assertEquals(SurgerySeverity.MAJOR, rule.consequence().severity());
        Assertions.assertTrue(rule.consequence().abort());
        Assertions.assertTrue(rule.consequence().resetProgress());
    }

    @Test
    void deserializesLethalDamageRule() throws Exception {
        SurgeryInterruptionRule rule = readRule("""
                type: LETHAL_DAMAGE
                consequence:
                  severity: CRITICAL
                  abort: true
                  lockout-duration: 5m
                """);
        Assertions.assertInstanceOf(LethalDamageInterruptionRule.class, rule);
        Assertions.assertEquals(SurgeryInterruptionRuleType.LETHAL_DAMAGE, rule.type());
        Assertions.assertEquals(SurgerySeverity.CRITICAL, rule.consequence().severity());
        Assertions.assertEquals(Duration.ofMinutes(5), rule.consequence().lockoutDuration());
    }

    @Test
    void acceptsHyphenatedAndLowercaseTypeStrings() throws Exception {
        SurgeryInterruptionRule rule = readRule("""
                type: lethal-damage
                consequence:
                  severity: CRITICAL
                """);
        Assertions.assertInstanceOf(LethalDamageInterruptionRule.class, rule);
    }

    @Test
    void rejectsMissingTypeField() {
        SerializationException ex = Assertions.assertThrows(SerializationException.class, () -> readRule("""
                distance-threshold: 3.0
                consequence:
                  severity: MINOR
                """));
        Assertions.assertTrue(ex.getMessage().contains("Missing surgery interruption rule type"));
    }

    @Test
    void rejectsUnknownTypeValue() {
        SerializationException ex = Assertions.assertThrows(SerializationException.class, () -> readRule("""
                type: NONSENSE
                consequence:
                  severity: MINOR
                """));
        Assertions.assertTrue(ex.getMessage().contains("Unknown SurgeryInterruptionRuleType"));
    }

    @Test
    void rejectsMovementRuleMissingDistanceThreshold() {
        Assertions.assertThrows(SerializationException.class, () -> readRule("""
                type: MOVEMENT
                consequence:
                  severity: MINOR
                """));
    }

    @Test
    void rejectsDamageRuleMissingHpThreshold() {
        Assertions.assertThrows(SerializationException.class, () -> readRule("""
                type: DAMAGE
                consequence:
                  severity: MAJOR
                  abort: true
                """));
    }

    @Test
    void deserializesListOfMixedRules() throws Exception {
        YamlConfigurationLoader loader = loader("""
                rules:
                  - type: MOVEMENT
                    distance-threshold: 3.0
                    consequence:
                      severity: MINOR
                      success-chance-multiplier: 0.85
                  - type: DAMAGE
                    hp-threshold: 4.0
                    consequence:
                      severity: MAJOR
                      abort: true
                  - type: LETHAL_DAMAGE
                    consequence:
                      severity: CRITICAL
                      abort: true
                      lockout-duration: 5m
                """);
        List<SurgeryInterruptionRule> rules = loader.load().node("rules")
                .getList(SurgeryInterruptionRule.class);
        Assertions.assertNotNull(rules);
        Assertions.assertEquals(3, rules.size());
        Assertions.assertInstanceOf(MovementInterruptionRule.class, rules.get(0));
        Assertions.assertInstanceOf(DamageInterruptionRule.class, rules.get(1));
        Assertions.assertInstanceOf(LethalDamageInterruptionRule.class, rules.get(2));
    }

    @Test
    void roundTripsMovementRule() throws Exception {
        SurgeryInterruptionRule original = new MovementInterruptionRule(
                6.0D,
                new SurgeryInterruptionConsequence(
                        SurgerySeverity.MAJOR, 1.0D, true, true, null, List.of()));
        String yaml = writeRule(original);
        Assertions.assertTrue(yaml.contains("type: MOVEMENT"), () -> "type discriminator missing in:\n" + yaml);
        SurgeryInterruptionRule round = readRule(yaml);
        Assertions.assertEquals(original, round);
    }

    private static SurgeryInterruptionRule readRule(String yaml) throws Exception {
        return loader(yaml).load().get(SurgeryInterruptionRule.class);
    }

    private static String writeRule(SurgeryInterruptionRule rule) throws Exception {
        StringWriter writer = new StringWriter();
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .sink(() -> new BufferedWriter(writer))
                .build();
        CommentedConfigurationNode node = CommentedConfigurationNode.root(loader.defaultOptions());
        node.set(SurgeryInterruptionRule.class, rule);
        loader.save(node);
        return writer.toString();
    }

    private static YamlConfigurationLoader loader(String yaml) {
        return YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .source(() -> new BufferedReader(new StringReader(yaml)))
                .build();
    }
}
