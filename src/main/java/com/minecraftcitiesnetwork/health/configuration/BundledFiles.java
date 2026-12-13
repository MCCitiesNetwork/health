package com.minecraftcitiesnetwork.health.configuration;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/** Puts the files shipped in the jar into the data folder. Never writes to one the operator has. */
public final class BundledFiles {

    private static final String REFERENCE_FOLDER = "defaults";

    private final Path dataFolder;
    private final Logger logger;

    public BundledFiles(@NotNull Path dataFolder, @NotNull Logger logger) {
        this.dataFolder = dataFolder;
        this.logger = logger;
    }

    /**
     * Refreshes {@code defaults/<name>}, and creates the operator's own copy if there is none.
     *
     * @return the operator's file
     */
    @NotNull
    public Path install(@NotNull String name) throws IOException {
        Path reference = writeReference(name);
        Path file = this.dataFolder.resolve(name);
        if (Files.notExists(file)) {
            Files.copy(reference, file);
        }
        return file;
    }

    /** Refreshes {@code defaults/<name>}, which shows operators what this version ships. */
    @NotNull
    public Path writeReference(@NotNull String name) throws IOException {
        Path reference = this.dataFolder.resolve(REFERENCE_FOLDER).resolve(name);
        Files.createDirectories(reference.getParent());
        try (InputStream bundled = BundledFiles.class.getResourceAsStream("/" + name)) {
            if (bundled == null) {
                throw new IOException("No bundled " + name + " in the jar");
            }
            Files.write(reference, bundled.readAllBytes());
        }
        return reference;
    }

    /**
     * Installs and reads a file. A key the operator's copy lacks takes the bundled value in the result,
     * and one warning names them all.
     *
     * @param operatorDefined paths of maps whose entries the operator chooses, so none is missing
     */
    @NotNull
    public ConfigurationNode read(@NotNull String name, @NotNull Set<String> operatorDefined,
                                  @NotNull TypeSerializerCollection serializers) throws IOException {
        ConfigurationNode operator = load(install(name), serializers);
        List<String> missing = new ArrayList<>();
        fillMissing("", load(this.dataFolder.resolve(REFERENCE_FOLDER).resolve(name), serializers), operator,
                operatorDefined, missing);
        if (!missing.isEmpty()) {
            missing.sort(null);
            this.logger.warning(name + " is missing settings: " + missing
                    + ". Using the values from " + REFERENCE_FOLDER + "/" + name + ".");
        }
        return operator;
    }

    @NotNull
    private static ConfigurationNode load(@NotNull Path file, @NotNull TypeSerializerCollection serializers)
            throws IOException {
        return YamlConfigurationLoader.builder().path(file)
                .defaultOptions(options -> options.serializers(serializers)).build().load();
    }

    private static void fillMissing(@NotNull String path, @NotNull ConfigurationNode bundled,
                                    @NotNull ConfigurationNode operator, @NotNull Set<String> operatorDefined,
                                    @NotNull List<String> missing) {
        if (!bundled.isMap() || operatorDefined.contains(path)) {
            if (operator.virtual()) {
                missing.add(path);
                operator.from(bundled);
            }
            return;
        }
        bundled.childrenMap().forEach((key, child) -> fillMissing(path.isEmpty() ? key.toString() : path + "." + key,
                child, operator.node(key), operatorDefined, missing));
    }
}
