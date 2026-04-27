package com.minecraftcitiesnetwork.health.disease.model.serializer;

import io.leangen.geantyref.GenericTypeReflector;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.DamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.LethalDamageInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.MovementInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRule;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRuleType;

import javax.annotation.Nonnull;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Reads the {@code type:} discriminator off the YAML node, resolves it to a
 * {@link SurgeryInterruptionRuleType} enum value, and dispatches to the corresponding record's
 * auto-derived deserializer. Modeled on
 * {@code com.minecraftcitiesnetwork.health.disease.model.infection.serializer.InfectionCriteriaDataSerializer}.
 */
public class SurgeryInterruptionRuleSerializer implements TypeSerializer<SurgeryInterruptionRule> {

    public static final String KEY_RULE_TYPE = "type";

    private final Map<SurgeryInterruptionRuleType, Class<? extends SurgeryInterruptionRule>> knownTypes;

    public SurgeryInterruptionRuleSerializer(
            @Nonnull Map<SurgeryInterruptionRuleType, Type> knownTypes
    ) {
        this.knownTypes = HashMap.newHashMap(knownTypes.size());
        for (Map.Entry<SurgeryInterruptionRuleType, Type> entry : knownTypes.entrySet()) {
            SurgeryInterruptionRuleType ruleType = entry.getKey();
            Type type = entry.getValue();
            Class<?> erased = GenericTypeReflector.erase(type);
            if (!SurgeryInterruptionRule.class.isAssignableFrom(erased)) {
                throw new IllegalArgumentException(type.getTypeName() + " does not implement SurgeryInterruptionRule!");
            }
            this.knownTypes.put(ruleType, erased.asSubclass(SurgeryInterruptionRule.class));
        }
    }

    @Nonnull
    public static SurgeryInterruptionRuleSerializer createDefault() {
        Map<SurgeryInterruptionRuleType, Type> knownTypes = new HashMap<>();
        knownTypes.put(SurgeryInterruptionRuleType.MOVEMENT, MovementInterruptionRule.class);
        knownTypes.put(SurgeryInterruptionRuleType.DAMAGE, DamageInterruptionRule.class);
        knownTypes.put(SurgeryInterruptionRuleType.LETHAL_DAMAGE, LethalDamageInterruptionRule.class);
        return new SurgeryInterruptionRuleSerializer(knownTypes);
    }

    @Override
    public SurgeryInterruptionRule deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String rawType = node.node(KEY_RULE_TYPE).getString();
        if (rawType == null) {
            throw new SerializationException("Missing surgery interruption rule type!");
        }
        SurgeryInterruptionRuleType ruleType;
        try {
            ruleType = SurgeryInterruptionRuleType.valueOf(rawType.toUpperCase(Locale.ENGLISH).replace('-', '_'));
        } catch (IllegalArgumentException ex) {
            throw new SerializationException("Unknown SurgeryInterruptionRuleType: " + rawType);
        }
        Class<? extends SurgeryInterruptionRule> knownType = this.knownTypes.get(ruleType);
        if (knownType == null) {
            throw new SerializationException("Unsupported SurgeryInterruptionRuleType: " + ruleType);
        }
        SurgeryInterruptionRule rule = node.get(knownType);
        if (rule == null) {
            throw new SerializationException("Failed to deserialize SurgeryInterruptionRule for type: " + ruleType);
        }
        return rule;
    }

    @Override
    public void serialize(Type type, @Nullable SurgeryInterruptionRule obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            node.removeChild(KEY_RULE_TYPE);
            return;
        }
        node.node(KEY_RULE_TYPE).set(obj.type());
        @SuppressWarnings({"rawtypes", "unchecked"})
        Class raw = obj.getClass();
        node.set(raw, obj);
    }
}
