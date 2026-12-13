package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;

import java.lang.reflect.Type;

public class TemperatureSerializer extends ReadOnlySerializer<TemperatureData> {

    private static final String KEY_TEMPERATURE = "temperature";
    private static final String KEY_OPERATOR = "operator";

    @Override
    public TemperatureData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        double temperature = node.node(KEY_TEMPERATURE).getDouble();
        ComparisonOperator operator = node.node(KEY_OPERATOR).get(ComparisonOperator.class);
        if (operator == null) {
            throw new SerializationException("Operator is empty!");
        }
        return new TemperatureData(temperature, operator);
    }
}
