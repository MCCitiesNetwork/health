package com.minecraftcitiesnetwork.health.disease.model;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.time.Duration;

public class SideEffectDataSerializer extends ReadOnlySerializer<SideEffectData> {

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
}
