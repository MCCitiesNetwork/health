package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;

/** Reads an infection criterion with the serializer its {@code type} names. */
public class InfectionCriteriaDataSerializer extends ReadOnlySerializer<InfectionCriteriaData> {

    private static final String KEY_CRITERIA_TYPE = "type";

    private final Map<DefaultInfectionCriteria, TypeSerializer<? extends InfectionCriteriaData>> serializers = Map.of(
            DefaultInfectionCriteria.BIOME, new BiomeDataSerializer(),
            DefaultInfectionCriteria.CONSUMPTION, new ConsumptionDataSerializer(),
            DefaultInfectionCriteria.DAMAGE, new DamageDataSerializer(),
            DefaultInfectionCriteria.ENTITY_PROXIMITY, new EntityProximityDataSerializer(),
            DefaultInfectionCriteria.MOB_DAMAGE, new MobDamageDataSerializer(),
            DefaultInfectionCriteria.TEMPERATURE, new TemperatureSerializer());

    @Override
    public InfectionCriteriaData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String rawType = node.node(KEY_CRITERIA_TYPE).getString();
        if (rawType == null) {
            throw new SerializationException("Missing criteria type!");
        }
        DefaultInfectionCriteria criteria;
        try {
            criteria = DefaultInfectionCriteria.valueOf(rawType.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException ex) {
            throw new SerializationException("Unknown infection criterion type: " + rawType);
        }
        return this.serializers.get(criteria).deserialize(type, node);
    }
}
