package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.configuration.YamlMappingLoader;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.registry.SimpleRegistry;
import org.jetbrains.annotations.NotNull;

import org.spongepowered.configurate.serialize.TypeSerializerCollection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Builds every game model from the data folder without touching the ones in use, so the caller can
 * decide whether the result is good enough to swap in.
 */
public final class GameModelLoader {

    private final Path dataFolder;
    private final Logger logger;

    public GameModelLoader(@NotNull Path dataFolder, @NotNull Logger logger) {
        this.dataFolder = dataFolder;
        this.logger = logger;
    }

    public @NotNull LoadedModels load() throws IOException {
        // Diseases look up symptoms, and treatments and vaccines look up diseases, so order matters.
        GameModelRegistry<Symptom> symptoms = new SimpleRegistry<>("loading:symptoms");
        GameModelRegistry<Disease> diseases = new SimpleRegistry<>("loading:diseases");
        TypeSerializerCollection serializers = Serializers.createDefaults();
        return new LoadedModels(
                loadCategory("symptoms", SymptomModelData.class, Symptom::new, symptoms, serializers),
                loadCategory("diseases", DiseaseModelData.class, data -> new Disease(symptoms, data), diseases,
                        serializers),
                loadCategory("treatments", ItemTreatmentModelData.class,
                        data -> new ItemTreatment(diseases, data), new SimpleRegistry<>("loading:treatments"), serializers),
                loadCategory("vaccines", VaccineModelData.class,
                        data -> new Vaccine(diseases, data), new SimpleRegistry<>("loading:vaccines"), serializers));
    }

    private <T extends Identifiable, D> LoadedModels.@NotNull Category<T> loadCategory(
            @NotNull String folderName,
            @NotNull Class<D> dataClass,
            @NotNull Function<D, T> modelFactory,
            @NotNull GameModelRegistry<T> registry,
            @NotNull TypeSerializerCollection serializers
    ) throws IOException {
        Path folder = this.dataFolder.resolve(folderName);
        if (!Files.isDirectory(folder)) {
            Files.createDirectories(folder);
            this.logger.warning("No " + folderName + " found: the folder did not exist.");
            return new LoadedModels.Category<>(List.of(), true);
        }
        boolean complete = true;
        for (Path file : modelFiles(folder)) {
            try {
                D data = YamlMappingLoader.load(file, dataClass, serializers);
                registry.register(modelFactory.apply(data));
            } catch (IOException | RuntimeException ex) {
                complete = false;
                this.logger.log(Level.WARNING, "Failed to load " + folderName + "/" + file.getFileName(), ex);
            }
        }
        return new LoadedModels.Category<>(List.copyOf(registry.values()), complete);
    }

    private static @NotNull List<Path> modelFiles(@NotNull Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    // Files such as .DS_Store are not the operator's and must not fail a load.
                    .filter(file -> !file.getFileName().toString().startsWith("."))
                    .sorted()
                    .toList();
        }
    }
}
