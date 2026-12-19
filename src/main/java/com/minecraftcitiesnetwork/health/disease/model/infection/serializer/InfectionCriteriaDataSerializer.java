package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;

/** Reads an infection criterion as the record its {@code type} names. */
public class InfectionCriteriaDataSerializer extends ReadOnlySerializer<InfectionCriteriaData> {

    @Override
    public InfectionCriteriaData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        DefaultInfectionCriteria criteria = node.node("type").get(DefaultInfectionCriteria.class);
        if (criteria == null) {
            throw new SerializationException("Missing criteria type!");
        }
        return node.get(criteria.dataClass());
    }
}
