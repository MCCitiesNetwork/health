package com.minecraftcitiesnetwork.health.utils.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedReader;
import java.io.StringReader;
import java.time.Duration;

class DurationSerializerTest {

    private static final TypeSerializerCollection SERIALIZERS = TypeSerializerCollection.defaults().childBuilder()
            .registerExact(Duration.class, new DurationSerializer())
            .build();

    @Test
    void deserializesDurationStringsFromYaml() throws Exception {
        Assertions.assertEquals(Duration.ofSeconds(1), readScalar("'1s'"));
        Assertions.assertEquals(Duration.ofMinutes(30), readScalar("'30m'"));
        Assertions.assertEquals(Duration.ofMillis(50), readScalar("'1t'"));
        Assertions.assertEquals(Duration.ofHours(27), readScalar("'1d3h'"));
    }

    @Test
    void rejectsInvalidValues() {
        Assertions.assertThrows(SerializationException.class, () -> readScalar("'nonsense'"));
        Assertions.assertThrows(SerializationException.class, () -> readScalar("'100'"));
        Assertions.assertThrows(SerializationException.class, () -> readScalar("''"));
    }

    private static Duration readScalar(String yamlScalar) throws Exception {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .source(() -> new BufferedReader(new StringReader(yamlScalar + "\n")))
                .build();
        return loader.load().get(Duration.class);
    }
}
