package com.minecraftcitiesnetwork.health;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

class PluginDescriptorTest {

    private static String resource(String name) throws IOException {
        try (InputStream stream = PluginDescriptorTest.class.getResourceAsStream(name)) {
            Assertions.assertNotNull(stream, name + " is not on the classpath");
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static ConfigurationNode descriptor() throws IOException {
        String yaml = resource("/paper-plugin.yml");
        return YamlConfigurationLoader.builder().source(() -> new BufferedReader(new StringReader(yaml))).build().load();
    }

    @Test
    void theDescriptorNamesRealClassesAndHasItsVersionExpanded() throws IOException {
        ConfigurationNode descriptor = descriptor();

        Assertions.assertEquals(DiseasePlugin.class.getName(), descriptor.node("main").getString());
        Assertions.assertEquals(HealthPluginLoader.class.getName(), descriptor.node("loader").getString());
        Assertions.assertFalse(resource("/paper-plugin.yml").contains("${"), "a placeholder was not expanded");
    }

    @Test
    void everyPluginHealthLinksAgainstIsOnItsClasspath() throws IOException {
        ConfigurationNode server = descriptor().node("dependencies", "server");

        for (String plugin : List.of("WorldEdit", "WorldGuard", "Nexo", "PlaceholderAPI", "Essentials")) {
            Assertions.assertTrue(server.node(plugin, "join-classpath").getBoolean(), plugin);
            Assertions.assertEquals("BEFORE", server.node(plugin, "load").getString(), plugin);
        }
        Assertions.assertFalse(server.node("PlaceholderAPI", "required").getBoolean(true));
        Assertions.assertFalse(server.node("Essentials", "required").getBoolean(true));
    }

    @Test
    void theLoaderResolvesTheDatabaseLibraries() throws IOException {
        List<String> libraries;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                PluginDescriptorTest.class.getResourceAsStream("/paper-libraries.txt"), StandardCharsets.UTF_8))) {
            libraries = HealthPluginLoader.parse(reader);
        }

        Assertions.assertEquals(2, libraries.size());
        for (String library : libraries) {
            Assertions.assertTrue(library.matches("[\\w.-]+:[\\w.-]+:[\\w.-]+"), library);
        }
    }

    @Test
    void commentsAndBlankLinesAreNotLibraries() throws IOException {
        Assertions.assertEquals(List.of("a:b:1"), HealthPluginLoader.parse(
                new BufferedReader(new StringReader("# why\n\n  a:b:1  \n"))));
    }
}
