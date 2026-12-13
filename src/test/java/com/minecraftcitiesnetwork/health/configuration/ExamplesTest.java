package com.minecraftcitiesnetwork.health.configuration;

import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.TreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.spongepowered.configurate.util.NamingSchemes;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.lang.reflect.Field;
import java.util.Map;


/** Operators copy from {@code defaults/examples.yml}, so everything in it has to load. */
@ExtendWith(MockBukkitExtension.class)
class ExamplesTest {

    private static ConfigurationNode examples() throws ConfigurateException {
        return YamlConfigurationLoader.builder()
                .url(ExamplesTest.class.getResource("/examples.yml"))
                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                .build().load();
    }

    @Test
    void everyOptionIsShown() throws ConfigurateException {
        Map<String, Class<? extends Record>> models = Map.of("disease", DiseaseModelData.class,
                "symptom", SymptomModelData.class, "treatment", TreatmentModelData.class,
                "vaccine", VaccineModelData.class);
        for (Map.Entry<String, Class<? extends Record>> model : models.entrySet()) {
            for (Field field : model.getValue().getDeclaredFields()) {
                if (!field.isAnnotationPresent(Setting.class)) {
                    continue;
                }
                String key = field.getAnnotation(Setting.class).value();
                if (key.isEmpty()) {
                    key = NamingSchemes.LOWER_CASE_DASHED.coerce(field.getName());
                }
                Assertions.assertFalse(examples().node(model.getKey(), key).virtual(), model.getKey() + ": " + key);
            }
        }
    }

    @Test
    void everyExampleLoads() throws ConfigurateException {
        ConfigurationNode examples = examples();

        DiseaseModelData disease = examples.node("disease").require(DiseaseModelData.class);
        SymptomModelData symptom = examples.node("symptom").require(SymptomModelData.class);
        Assertions.assertEquals(6, disease.infectionData().infectionCriterion().size());
        Assertions.assertEquals(5, symptom.actions().size());
        Assertions.assertNotNull(examples.node("treatment").require(TreatmentModelData.class));
        Assertions.assertNotNull(examples.node("vaccine").require(VaccineModelData.class));
    }
}
