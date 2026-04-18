package tr.zeltuv.democracy.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.disease.VaccineModelData;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.disease.model.ItemTreatmentModelData;
import tr.zeltuv.democracy.disease.model.SymptomModelData;
import tr.zeltuv.democracy.utils.model.Serializers;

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
            loader.save(root);
        } catch (IOException ex) {
            log.warning("Failed to write dummy data!");
            ex.printStackTrace();
        }
    }
}
