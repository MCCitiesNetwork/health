package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import io.leangen.geantyref.GenericTypeReflector;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.BadTreatmentData;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaType;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class InfectionCriteriaDataSerializer implements TypeSerializer<InfectionCriteriaData> {

    public static final String KEY_CRITERIA_TYPE = "type";

    private final Map<InfectionCriteriaType, Class<? extends InfectionCriteriaData>> knownTypes;
    private final Map<Type, TypeSerializer<? extends InfectionCriteriaData>> knownSerializers;

    public InfectionCriteriaDataSerializer(
            @NotNull Map<InfectionCriteriaType, Type> knownTypes,
            @NotNull Map<Type, TypeSerializer<? extends InfectionCriteriaData>> knownSerializers
    ) {
        this.knownTypes = HashMap.newHashMap(knownTypes.size());
        for (Map.Entry<InfectionCriteriaType, Type> entry : knownTypes.entrySet()) {
            InfectionCriteriaType criteriaType = entry.getKey();
            Type type = entry.getValue();
            Class<?> erased = GenericTypeReflector.erase(type);
            if (!InfectionCriteriaData.class.isAssignableFrom(erased)) {
                throw new IllegalArgumentException(type.getTypeName() + " does not implement InfectionCriteriaData!");
            }
            this.knownTypes.put(criteriaType, erased.asSubclass(InfectionCriteriaData.class));
        }
        for (Type type : knownSerializers.keySet()) {
            Class<?> erased = GenericTypeReflector.erase(type);
            if (!InfectionCriteriaData.class.isAssignableFrom(erased)) {
                throw new IllegalArgumentException(type.getTypeName() + " does not implement InfectionCriteriaData!");
            }
        }
        this.knownSerializers = Map.copyOf(knownSerializers);
    }

    @NotNull
    public static Map<Type, TypeSerializer<? extends InfectionCriteriaData>> createDefaultSerializers() {
        Map<Type, TypeSerializer<? extends InfectionCriteriaData>> knownSerializers = new HashMap<>();
        knownSerializers.put(BiomeData.class, new BiomeDataSerializer());
        knownSerializers.put(ConsumptionData.class, new ConsumptionDataSerializer());
        knownSerializers.put(DamageData.class, new DamageDataSerializer());
        knownSerializers.put(EntityProximityData.class, new EntityProximityDataSerializer());
        knownSerializers.put(MobDamageData.class, new MobDamageDataSerializer());
        knownSerializers.put(TemperatureData.class, new TemperatureSerializer());
        knownSerializers.put(BadTreatmentData.class, new BadTreatmentDataSerializer());
        return knownSerializers;
    }

    @NotNull
    public static InfectionCriteriaDataSerializer createDefault() {
        Map<InfectionCriteriaType, Type> knownTypes = new HashMap<>();
        knownTypes.put(DefaultInfectionCriteria.BIOME, BiomeData.class);
        knownTypes.put(DefaultInfectionCriteria.CONSUMPTION, ConsumptionData.class);
        knownTypes.put(DefaultInfectionCriteria.DAMAGE, DamageData.class);
        knownTypes.put(DefaultInfectionCriteria.ENTITY_PROXIMITY, EntityProximityData.class);
        knownTypes.put(DefaultInfectionCriteria.MOB_DAMAGE, MobDamageData.class);
        knownTypes.put(DefaultInfectionCriteria.TEMPERATURE, TemperatureData.class);
        knownTypes.put(DefaultInfectionCriteria.BAD_TREATMENT, BadTreatmentData.class);
        return new InfectionCriteriaDataSerializer(knownTypes, createDefaultSerializers());
    }

    public static void ensureCriteriaType(@NotNull DefaultInfectionCriteria criteria,
                                          @NotNull ConfigurationNode root) throws SerializationException {
        DefaultInfectionCriteria actual = root.node(KEY_CRITERIA_TYPE).get(DefaultInfectionCriteria.class);
        if (criteria != actual) {
            throw new SerializationException("Expected: " + criteria + " Got: " + actual);
        }
    }

    public static void clear(@NotNull ConfigurationNode root) {
        root.removeChild(KEY_CRITERIA_TYPE);
    }

    public static void serialize(@NotNull DefaultInfectionCriteria dataType, @NotNull ConfigurationNode node)
            throws SerializationException{
        node.node(KEY_CRITERIA_TYPE).set(dataType);
    }

    @Override
    public InfectionCriteriaData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String rawType = node.node(KEY_CRITERIA_TYPE).getString();
        if (rawType == null) {
            throw new SerializationException("Missing criteria type!");
        }
        InfectionCriteriaType criteriaType;
        try {
            criteriaType = DefaultInfectionCriteria.valueOf(rawType.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException ex) {
            throw new SerializationException("Unknown InfectionCriteriaType: " + rawType);
        }
        Class<? extends InfectionCriteriaData> knownType = this.knownTypes.get(criteriaType);
        if (knownType == null) {
            throw new SerializationException("Unsupported InfectionCriteriaType: " + criteriaType);
        }
        TypeSerializer<? extends InfectionCriteriaData> serializer = this.knownSerializers.get(knownType);
        if (serializer == null) {
            throw new SerializationException("Unsupported InfectionCriteriaType: " + criteriaType);
        }
        return serializer.deserialize(knownType, node);
    }

    @Override
    @SuppressWarnings("rawtypes, unchecked")
    public void serialize(Type type, @Nullable InfectionCriteriaData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            clear(node);
            return;
        }
        TypeSerializer serializer = this.knownSerializers.get(obj.getClass());
        if (serializer != null) {
            serializer.serialize(type, obj, node);
        }
    }
}
