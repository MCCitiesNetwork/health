package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import io.leangen.geantyref.TypeToken;
import org.bukkit.entity.EntityType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;

import java.lang.reflect.Type;
import java.util.Map;

public class EntityProximityDataSerializer implements TypeSerializer<EntityProximityData> {

    private static final TypeToken<Map<EntityType, Integer>> TYPE_PROXIMITIES = new TypeToken<>() {
    };
    private static final String KEY_PROXIMITIES = "proximities";


    @Override
    public EntityProximityData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.ENTITY_PROXIMITY, node);
        Map<EntityType, Integer> proximities = node.node(KEY_PROXIMITIES).get(TYPE_PROXIMITIES);
        if (proximities == null || proximities.isEmpty()) {
            throw new SerializationException("Proxmities is empty!");
        }
        for (Map.Entry<EntityType, Integer> entry : proximities.entrySet()) {
            if (entry.getValue() <= 0) {
                throw new SerializationException("Invalid proximity! Entity Type: " + entry.getKey() + " Proximity: " + entry.getValue());
            }
        }
        return new EntityProximityData(proximities);
    }

    @Override
    public void serialize(Type type, @Nullable EntityProximityData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_PROXIMITIES);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.ENTITY_PROXIMITY, node);
        node.node(KEY_PROXIMITIES).set(TYPE_PROXIMITIES, obj.entityProximities());
    }
}
