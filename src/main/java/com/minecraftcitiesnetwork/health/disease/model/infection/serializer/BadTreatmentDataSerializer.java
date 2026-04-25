package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import io.leangen.geantyref.TypeToken;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.BadTreatmentData;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

public class BadTreatmentDataSerializer implements TypeSerializer<BadTreatmentData> {

    private static final TypeToken<Set<String>> APPLICABLE_TREATMENTS_TYPE = new TypeToken<>() {};
    private static final String KEY_APPLICABLE_TREATMENTS = "applicable-treatments";

    @Override
    public BadTreatmentData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.CONSUMPTION, node);
        List<String> treatmentIds = node.node(KEY_APPLICABLE_TREATMENTS).getList(String.class);
        if (treatmentIds == null || treatmentIds.isEmpty()) {
            throw new IllegalArgumentException("Applicable treatments is empty!");
        }
        return new BadTreatmentData(Set.copyOf(treatmentIds));
    }

    @Override
    public void serialize(Type type,
                          @Nullable BadTreatmentData obj,
                          ConfigurationNode node) throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_APPLICABLE_TREATMENTS);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.BAD_TREATMENT, node);
        node.node(KEY_APPLICABLE_TREATMENTS).set(APPLICABLE_TREATMENTS_TYPE, obj.applicableTreatments());
    }
}
