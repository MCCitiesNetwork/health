package com.minecraftcitiesnetwork.health.configuration;

import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.util.Set;

/** Operators copy from {@code defaults/examples.yml}, so everything in it has to load. */
class ExamplesTest {

    @BeforeEach
    void startServer() {
        MockBukkit.mock();
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void everyExampleLoads() throws ConfigurateException {
        ConfigurationNode examples = YamlConfigurationLoader.builder()
                .url(ExamplesTest.class.getResource("/examples.yml"))
                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                .build().load();

        DiseaseModelData disease = examples.node("disease").require(DiseaseModelData.class);
        SymptomModelData symptom = examples.node("symptom").require(SymptomModelData.class);
        Assertions.assertEquals(6, disease.infectionData().infectionCriterion().size());
        Assertions.assertEquals(5, symptom.actions().size());
        Assertions.assertNotNull(examples.node("treatment").require(ItemTreatmentModelData.class));
        Assertions.assertNotNull(examples.node("vaccine").require(VaccineModelData.class));
    }

    @Test
    void aConsumptionCriterionIsWrittenWithItsType() throws ConfigurateException {
        ConfigurationNode node = BasicConfigurationNode.root(
                ConfigurationOptions.defaults().serializers(Serializers.createDefaults()));
        InfectionCriteriaData written = new ConsumptionData(Set.of(Material.CHICKEN), Set.of());

        node.set(InfectionCriteriaData.class, written);

        Assertions.assertEquals(written, node.get(InfectionCriteriaData.class));
    }
}
