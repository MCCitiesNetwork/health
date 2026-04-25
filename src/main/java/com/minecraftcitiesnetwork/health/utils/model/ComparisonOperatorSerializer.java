package com.minecraftcitiesnetwork.health.utils.model;

import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.util.function.Predicate;

public class ComparisonOperatorSerializer extends ScalarSerializer<ComparisonOperator> {
    public ComparisonOperatorSerializer() {
        super(ComparisonOperator.class);
    }

    @Override
    public ComparisonOperator deserialize(Type type, Object obj) throws SerializationException {
        if (!(obj instanceof String operator)) {
            throw new IllegalArgumentException("Expecting string, got: " + obj.getClass().getName());
        }
        return switch (operator) {
            case "<" -> ComparisonOperator.LESS_THAN;
            case "<=" -> ComparisonOperator.LESS_THAN_OR_EQUAL;
            case "=" -> ComparisonOperator.EQUAL;
            case ">" -> ComparisonOperator.GREATER_THAN;
            case ">=" -> ComparisonOperator.GREATER_THAN_OR_EQUAL;
            default -> throw new SerializationException("Unrecognized comparison operator: " + operator);
        };
    }

    @Override
    protected Object serialize(ComparisonOperator item, Predicate<Class<?>> typeSupported) {
        return item.operator();
    }
}
