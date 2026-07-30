package com.minecraftcitiesnetwork.health.configuration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Object mapping of {@code configuration.yml} is otherwise only exercised at server start, so a
 * record component renamed or removed here fails at runtime rather than in the build.
 */
class BundledConfigurationTest {

    private static PluginRootConfig load(String yaml) throws IOException {
        Path file = Files.createTempFile("configuration", ".yml");
        try {
            Files.writeString(file, yaml);
            return YamlMappingLoader.loadPluginRoot(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void bundledConfigurationDeserializes() throws IOException {
        Path file = Files.createTempFile("configuration-bundled", ".yml");
        try (InputStream bundled = BundledConfigurationTest.class.getResourceAsStream("/configuration.yml")) {
            Assertions.assertNotNull(bundled, "configuration.yml is missing from the jar resources");
            Files.copy(bundled, file, StandardCopyOption.REPLACE_EXISTING);
            PluginRootConfig root = YamlMappingLoader.loadPluginRoot(file);
            Temperature temperature = root.temperature();
            Assertions.assertEquals(17.0D, temperature.defaultTemperature());
            Assertions.assertEquals(10.0D, temperature.coldBelow());
            Assertions.assertEquals(30.0D, temperature.hotAbove());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void temperatureBandsFallBackWhenThresholdsAreAbsent() throws IOException {
        PluginRootConfig root = load("""
                scope:
                  disabled-worlds: []
                  disabled-regions: {}
                placeholders:
                  none: "nothing"
                temperature:
                  default: 17.0
                  armor: {}
                  biome-offset: {}
                  biome-stay: {}
                  nether: 4.7
                  environment:
                    lava:
                      hold: 2.4
                      near: 1.2
                    night:
                      out-house: -1.3
                    rain:
                      out-house: -2.1
                    campfire:
                      distance: 5
                      temp: 2.3
                disease: {}
                """);
        Temperature temperature = root.temperature();
        Assertions.assertEquals(Temperature.DEFAULT_COLD_BELOW, temperature.coldBelow());
        Assertions.assertEquals(Temperature.DEFAULT_HOT_ABOVE, temperature.hotAbove());
    }

    @Test
    void bandForClassifiesAgainstTheConfiguredThresholds() throws IOException {
        Temperature temperature = load("""
                scope:
                  disabled-worlds: []
                  disabled-regions: {}
                placeholders:
                  none: "nothing"
                temperature:
                  default: 17.0
                  cold-below: 10.0
                  hot-above: 30.0
                  armor: {}
                  biome-offset: {}
                  biome-stay: {}
                  nether: 4.7
                  environment:
                    lava:
                      hold: 2.4
                      near: 1.2
                    night:
                      out-house: -1.3
                    rain:
                      out-house: -2.1
                    campfire:
                      distance: 5
                      temp: 2.3
                disease: {}
                """).temperature();
        Assertions.assertEquals(Temperature.Band.COLD, temperature.bandFor(9.9D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(10.0D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(30.0D));
        Assertions.assertEquals(Temperature.Band.HOT, temperature.bandFor(30.1D));
    }
}
