package com.minecraftcitiesnetwork.health.utils.model;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;

public class ComparisonOperatorSerializer extends ReadOnlySerializer<ComparisonOperator> {

    @Override
    public ComparisonOperator deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String symbol = node.getString();
        if (symbol == null) {
            return null;
        }
        for (ComparisonOperator operator : ComparisonOperator.values()) {
            if (operator.operator().equals(symbol)) {
                return operator;
            }
        }
        throw new SerializationException("Unrecognized comparison operator: " + symbol);
    }
}
