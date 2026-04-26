package com.minecraftcitiesnetwork.health.utils.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringReader;
import java.io.StringWriter;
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
    void serializesUsingLargestCleanlyDivisibleUnit() throws Exception {
        Assertions.assertEquals("1s", writeScalar(Duration.ofSeconds(1)));
        Assertions.assertEquals("5m", writeScalar(Duration.ofMinutes(5)));
        Assertions.assertEquals("2h", writeScalar(Duration.ofHours(2)));
        Assertions.assertEquals("3d", writeScalar(Duration.ofDays(3)));
        Assertions.assertEquals("1t", writeScalar(Duration.ofMillis(50)));
        Assertions.assertEquals("3t", writeScalar(Duration.ofMillis(150)));
    }

    @Test
    void rejectsInvalidValues() {
        Assertions.assertThrows(SerializationException.class, () -> readScalar("'nonsense'"));
        Assertions.assertThrows(SerializationException.class, () -> readScalar("'100'"));
        Assertions.assertThrows(SerializationException.class, () -> readScalar("''"));
    }

    @Test
    void roundTripsDurations() throws Exception {
        for (Duration original : new Duration[] {
                Duration.ofSeconds(45),
                Duration.ofMinutes(5),
                Duration.ofHours(2),
                Duration.ofDays(7),
                Duration.ofMillis(150)
        }) {
            String yaml = writeScalar(original);
            Assertions.assertEquals(original, readScalar("'" + yaml + "'"),
                    "round-trip for " + original);
        }
    }

    private static Duration readScalar(String yamlScalar) throws Exception {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .source(() -> new BufferedReader(new StringReader(yamlScalar + "\n")))
                .build();
        return loader.load().get(Duration.class);
    }

    private static String writeScalar(Duration duration) throws Exception {
        StringWriter writer = new StringWriter();
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .defaultOptions(opts -> opts.serializers(SERIALIZERS))
                .sink(() -> new BufferedWriter(writer))
                .build();
        ConfigurationOptions options = loader.defaultOptions();
        CommentedConfigurationNode node = CommentedConfigurationNode.root(options);
        node.set(Duration.class, duration);
        loader.save(node);
        return writer.toString().trim();
    }
}
