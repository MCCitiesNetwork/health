package com.minecraftcitiesnetwork.health.configuration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

class BundledFilesTest {

    @TempDir
    Path dataFolder;

    private final List<String> logged = new ArrayList<>();
    private BundledFiles files;

    @BeforeEach
    void init() {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                BundledFilesTest.this.logged.add(record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        this.files = new BundledFiles(this.dataFolder, logger);
    }

    private static String bundled(String name) throws IOException {
        try (InputStream resource = BundledFilesTest.class.getResourceAsStream("/" + name)) {
            return new String(resource.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void aMissingFileIsCreatedFromTheBundledOne() throws IOException {
        Path file = this.files.install("configuration.yml");

        Assertions.assertEquals(this.dataFolder.resolve("configuration.yml"), file);
        Assertions.assertEquals(bundled("configuration.yml"), Files.readString(file));
    }

    @Test
    void anOperatorsFileIsNeverWrittenTo() throws IOException {
        Path file = this.dataFolder.resolve("configuration.yml");
        Files.writeString(file, "# mine\n");

        this.files.install("configuration.yml");

        Assertions.assertEquals("# mine\n", Files.readString(file));
    }

    @Test
    void theReferenceCopyIsRefreshedOnEveryStart() throws IOException {
        Path reference = this.dataFolder.resolve("defaults/configuration.yml");
        Files.createDirectories(reference.getParent());
        Files.writeString(reference, "from an older version");

        this.files.install("configuration.yml");

        Assertions.assertEquals(bundled("configuration.yml"), Files.readString(reference));
    }

    @Test
    void missingKeysTakeTheBundledValueAndAreNamedInOneWarning() throws IOException {
        Files.writeString(this.dataFolder.resolve("configuration.yml"), bundled("configuration.yml")
                .replaceAll("(?m)^  cold-below.*\\R", "").replaceAll("(?m)^  nether.*\\R", ""));
        Temperature temperature = new PluginConfiguration(this.files).read().temperature();

        Assertions.assertEquals(10.0D, temperature.coldBelow());
        Assertions.assertEquals(4.7D, temperature.nether());

        Assertions.assertEquals(1, this.logged.size());
        Assertions.assertTrue(this.logged.getFirst().contains("[temperature.cold-below, temperature.nether]"),
                this.logged.getFirst());
    }

    @Test
    void entriesOfOperatorDefinedMapsAreNotMissingKeys() throws IOException {
        // Removing the river offset is a choice, not an outdated file.
        Files.writeString(this.dataFolder.resolve("configuration.yml"), bundled("configuration.yml")
                .replaceAll("(?m)^    RIVER.*\\R", "").replaceAll("(?m)^    HEAD.*\\R", ""));
        Temperature temperature = new PluginConfiguration(this.files).read().temperature();

        Assertions.assertEquals(List.of(), this.logged);
        Assertions.assertFalse(temperature.biomeOffset().containsKey("RIVER"));
    }

    @Test
    void anEmptiedMapStaysEmpty() throws IOException {
        Files.writeString(this.dataFolder.resolve("configuration.yml"), bundled("configuration.yml")
                .replaceAll("(?m)^  disabled-regions:\\R    world:\\R.*\\R", "  disabled-regions: {}\n"));
        Scope scope = new PluginConfiguration(this.files).read().scope();

        Assertions.assertEquals(List.of(), this.logged);
        Assertions.assertEquals(Map.of(), scope.disabledRegions());
    }
}
