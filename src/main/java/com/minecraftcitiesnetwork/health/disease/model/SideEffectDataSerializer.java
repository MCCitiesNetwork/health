package com.minecraftcitiesnetwork.health.disease.model;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import java.lang.reflect.Type;
import java.time.Duration;

public class SideEffectDataSerializer implements TypeSerializer<SideEffectData> {

    private static final String KEY_SYMPTOM_ID = "symptom-id";
    private static final String KEY_DURATION = "duration";
    private static final String KEY_CHANCE_PERCENT = "chance-percent";
    private static final String KEY_CAUSE = "cause";

    @Override
    public SideEffectData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String symptomId = node.node(KEY_SYMPTOM_ID).getString();
        if (symptomId == null) {
            throw new SerializationException("Missing symptom id!");
        }
        Duration duration = readDuration(node);
        SideEffectCause cause = node.node(KEY_CAUSE).get(SideEffectCause.class);
        if (cause == null) {
            throw new SerializationException("missing cause!");
        }
        double chance;
        if (cause == SideEffectCause.MISDIAGNOSIS) {
            ConfigurationNode chanceNode = node.node(KEY_CHANCE_PERCENT);
            if (chanceNode.isNull()) {
                throw new SerializationException(
                        "Chance-percent must be specified if the SideEffectCause is MISDIAGNOSIS");
            }
            chance = chanceNode.getDouble();
        } else {
            chance = 0;
        }
        return new SideEffectData(symptomId, duration, chance, cause);
    }

    private static Duration readDuration(ConfigurationNode node) throws SerializationException {
        ConfigurationNode durationNode = node.node(KEY_DURATION);
        String stringValue = durationNode.getString();
        if (stringValue == null || stringValue.isBlank()) {
            throw new SerializationException("Missing duration!");
        }
        try {
            return DurationParser.parse(stringValue.trim());
        } catch (IllegalArgumentException ex) {
            SerializationException wrapped = new SerializationException(
                    "Invalid duration: " + stringValue);
            wrapped.initCause(ex);
            throw wrapped;
        }
    }

    @Override
    public void serialize(Type type,
                          @Nullable SideEffectData obj,
                          ConfigurationNode node) throws SerializationException {
        if (obj == null) {
            node.removeChild(KEY_SYMPTOM_ID);
            node.removeChild(KEY_DURATION);
            node.removeChild(KEY_CAUSE);
            node.removeChild(KEY_CHANCE_PERCENT);
            return;
        }
        node.removeChild(KEY_CHANCE_PERCENT);
        node.node(KEY_SYMPTOM_ID).set(String.class, obj.symptomId());
        node.node(KEY_DURATION).set(String.class, obj.duration().getSeconds() + "s");
        node.node(KEY_CAUSE).set(SideEffectCause.class, obj.cause());
        if (obj.cause() == SideEffectCause.MISDIAGNOSIS) {
            node.node(KEY_CHANCE_PERCENT).set(Double.class, obj.chancePercent());
        }
    }
}
