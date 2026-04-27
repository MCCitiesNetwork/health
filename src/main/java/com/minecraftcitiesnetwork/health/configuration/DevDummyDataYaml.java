package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Development-only dummy YAML read/write. Configurate nodes are confined to this class.
 */
public final class DevDummyDataYaml {

    private DevDummyDataYaml() {
    }

    public static void loadExamples(File file, Logger log) {
        try {
            var loader = YamlConfigurationLoader.builder()
                    .file(file)
                    .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                    .indent(2)
                    .nodeStyle(NodeStyle.BLOCK)
                    .build();
            ConfigurationNode root = loader.load();
            root.node("example-disease").get(DiseaseModelData.class);
            root.node("example-treatment").get(ItemTreatmentModelData.class);
            root.node("example-symptom").get(SymptomModelData.class);
            root.node("example-vaccine").get(VaccineModelData.class);
            root.node("example-surgery").get(SurgeryModelData.class);
        } catch (IOException ex) {
            log.warning("Failed to load dummy data");
            ex.printStackTrace();
        }
    }

    public static void saveTemplates(
            File file,
            DiseaseModelData diseaseModelData,
            SymptomModelData symptomModelData,
            ItemTreatmentModelData itemTreatmentModelData,
            VaccineModelData vaccineModelData,
            SurgeryModelData surgeryModelData,
            Logger log
    ) {
        try {
            var loader = YamlConfigurationLoader.builder()
                    .file(file)
                    .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                    .indent(2)
                    .nodeStyle(NodeStyle.BLOCK)
                    .build();
            ConfigurationNode root = loader.createNode();
            root.node("dummy-disease").set(diseaseModelData);
            root.node("dummy-symptom").set(symptomModelData);
            root.node("dummy-item-treatment").set(itemTreatmentModelData);
            root.node("dummy-vaccine").set(vaccineModelData);
            root.node("dummy-surgery").set(surgeryModelData);
            loader.save(root);
        } catch (IOException ex) {
            log.warning("Failed to write dummy data!");
            ex.printStackTrace();
        }
    }
}
