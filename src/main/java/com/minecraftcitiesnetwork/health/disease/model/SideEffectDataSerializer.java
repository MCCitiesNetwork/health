package com.minecraftcitiesnetwork.health.disease.model;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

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
        Duration duration = node.node(KEY_DURATION).get(Duration.class);
        if (duration == null) {
            throw new SerializationException("Missing duration!");
        }
        SideEffectCause cause = node.node(KEY_CAUSE).get(SideEffectCause.class);
        if (cause == null) {
            throw new SerializationException("missing cause!");
        }
        double chance;
        if (cause == SideEffectCause.MISDIAGNOSIS || cause == SideEffectCause.SURGERY_INTERRUPTED) {
            ConfigurationNode chanceNode = node.node(KEY_CHANCE_PERCENT);
            if (chanceNode.isNull()) {
                throw new SerializationException(
                        "Chance-percent must be specified if the SideEffectCause is " + cause);
            }
            chance = chanceNode.getDouble();
        } else {
            chance = 0;
        }
        return new SideEffectData(symptomId, duration, chance, cause);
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
        node.node(KEY_DURATION).set(Duration.class, obj.duration());
        node.node(KEY_CAUSE).set(SideEffectCause.class, obj.cause());
        if (obj.cause() == SideEffectCause.MISDIAGNOSIS || obj.cause() == SideEffectCause.SURGERY_INTERRUPTED) {
            node.node(KEY_CHANCE_PERCENT).set(Double.class, obj.chancePercent());
        }
    }
}
