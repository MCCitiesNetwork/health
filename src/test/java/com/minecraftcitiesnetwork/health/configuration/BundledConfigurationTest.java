package com.minecraftcitiesnetwork.health.configuration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Object mapping of {@code configuration.yml} is otherwise only exercised at server start, so a
 * record component renamed or removed here fails at runtime rather than in the build.
 */
class BundledConfigurationTest {

    @TempDir
    Path folder;

    private static String bundled() throws IOException {
        try (InputStream bundled = BundledConfigurationTest.class.getResourceAsStream("/configuration.yml")) {
            return new String(bundled.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Temperature temperatureIn(String yaml) throws IOException {
        Path file = Files.writeString(this.folder.resolve("configuration.yml"), yaml);
        return YamlMappingLoader.load(file, PluginRootConfig.class, Serializers.createDefaults()).temperature();
    }

    @Test
    void bundledConfigurationDeserializes() throws IOException {
        Temperature temperature = temperatureIn(bundled());
        Assertions.assertEquals(17.0D, temperature.defaultTemperature());
        Assertions.assertEquals(10.0D, temperature.coldBelow());
        Assertions.assertEquals(30.0D, temperature.hotAbove());
    }

    @Test
    void temperatureBandsFallBackWhenThresholdsAreAbsent() throws IOException {
        String withoutThresholds = bundled().replaceAll("(?m)^ *(cold-below|hot-above):.*$", "");
        Assertions.assertNotEquals(bundled(), withoutThresholds);

        Temperature temperature = temperatureIn(withoutThresholds);
        Assertions.assertEquals(Temperature.DEFAULT_COLD_BELOW, temperature.coldBelow());
        Assertions.assertEquals(Temperature.DEFAULT_HOT_ABOVE, temperature.hotAbove());
    }

    @Test
    void bandForClassifiesAgainstTheConfiguredThresholds() throws IOException {
        Temperature temperature = temperatureIn(bundled());
        Assertions.assertEquals(Temperature.Band.COLD, temperature.bandFor(9.9D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(10.0D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(30.0D));
        Assertions.assertEquals(Temperature.Band.HOT, temperature.bandFor(30.1D));
    }
}
