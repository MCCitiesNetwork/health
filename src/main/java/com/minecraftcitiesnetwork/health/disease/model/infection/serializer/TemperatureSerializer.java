package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;

import java.lang.reflect.Type;

public class TemperatureSerializer implements TypeSerializer<TemperatureData> {

    private static final String KEY_TEMPERATURE = "temperature";
    private static final String KEY_OPERATOR = "operator";

    @Override
    public TemperatureData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.TEMPERATURE, node);
        double temperature = node.node(KEY_TEMPERATURE).getDouble();
        ComparisonOperator operator = node.node(KEY_OPERATOR).get(ComparisonOperator.class);
        if (operator == null) {
            throw new SerializationException("Operator is empty!");
        }
        return new TemperatureData(temperature, operator);
    }

    @Override
    public void serialize(Type type, @Nullable TemperatureData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_OPERATOR);
            node.removeChild(KEY_TEMPERATURE);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.TEMPERATURE, node);
        node.node(KEY_OPERATOR).set(obj.comparisonOperator());
        node.node(KEY_TEMPERATURE).set(obj.temperature());
    }
}
