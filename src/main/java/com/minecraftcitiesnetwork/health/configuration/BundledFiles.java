package com.minecraftcitiesnetwork.health.configuration;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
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
        byte[] bundled = Files.readAllBytes(writeReference(name));
        Path file = this.dataFolder.resolve(name);
        if (Files.notExists(file)) {
            Files.write(file, bundled);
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
     * Logs one warning naming the keys the bundled file has and the operator's lacks.
     *
     * @param operatorDefined paths of maps whose entries the operator chooses, so none is missing
     */
    public void warnAboutMissingKeys(@NotNull String name, @NotNull Set<String> operatorDefined) throws IOException {
        List<String> missing = new ArrayList<>();
        collectMissing("", load(this.dataFolder.resolve(REFERENCE_FOLDER).resolve(name)),
                load(this.dataFolder.resolve(name)), operatorDefined, missing);
        if (!missing.isEmpty()) {
            missing.sort(null);
            this.logger.warning(name + " is missing settings: " + missing
                    + ". See " + REFERENCE_FOLDER + "/" + name + " for their default values.");
        }
    }

    @NotNull
    private static ConfigurationNode load(@NotNull Path file) throws IOException {
        return YamlConfigurationLoader.builder().path(file).build().load();
    }

    private static void collectMissing(@NotNull String path, @NotNull ConfigurationNode bundled,
                                       @NotNull ConfigurationNode operator, @NotNull Set<String> operatorDefined,
                                       @NotNull List<String> missing) {
        if (!bundled.isMap() || operatorDefined.contains(path)) {
            if (operator.virtual()) {
                missing.add(path);
            }
            return;
        }
        bundled.childrenMap().forEach((key, child) -> collectMissing(path.isEmpty() ? key.toString() : path + "." + key,
                child, operator.node(key), operatorDefined, missing));
    }
}
