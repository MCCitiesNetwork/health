package com.minecraftcitiesnetwork.health.disease.model.infection;

import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.Set;

/** {@code ExamplesTest} covers a complete criterion of every type. */
class InfectionCriteriaDataSerializerTest {

    @BeforeEach
    void startServer() {
        MockBukkit.mock();
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    private static InfectionCriteriaData read(String yaml) throws ConfigurateException {
        return YamlConfigurationLoader.builder()
                .source(() -> new BufferedReader(new StringReader(yaml)))
                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                .build().load().get(InfectionCriteriaData.class);
    }

    @Test
    void consumptionNeedsOnlyOneKindOfItem() throws ConfigurateException {
        Assertions.assertEquals(new ConsumptionData(Set.of(Material.CHICKEN), Set.of()),
                read("{type: consumption, minecraft-items: [CHICKEN]}"));
        Assertions.assertEquals(new ConsumptionData(Set.of(), Set.of("pancake")),
                read("{type: CONSUMPTION, nexo-items: [pancake]}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{temperature: 1.0}",
            "{type: SNEEZE}",
            "{type: BIOME}",
            "{type: BIOME, allowed-biomes: []}",
            "{type: BIOME, allowed-biomes: [minecraft:nowhere]}",
            "{type: CONSUMPTION}",
            "{type: DAMAGE, damage-thresholds: {FIRE: 0}}",
            "{type: ENTITY_PROXIMITY, proximities: {ZOMBIE: -1}}",
            "{type: MOB_DAMAGE, entities: [WOLF]}",
            "{type: MOB_DAMAGE, entities: [WOLF], damage-threshold: 0}",
            "{type: TEMPERATURE, temperature: 1.0}",
            "{type: TEMPERATURE, temperature: 1.0, operator: '=>'}"
    })
    void anIncompleteOrInvalidCriterionIsRejected(String yaml) {
        Assertions.assertThrows(ConfigurateException.class, () -> read(yaml));
    }
}
