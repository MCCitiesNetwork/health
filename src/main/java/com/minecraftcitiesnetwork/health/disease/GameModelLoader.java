package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import com.minecraftcitiesnetwork.health.configuration.YamlFiles;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.TreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import org.spongepowered.configurate.serialize.TypeSerializerCollection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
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
        GameModelRegistry<Symptom> symptoms = new GameModelRegistry<>();
        GameModelRegistry<Disease> diseases = new GameModelRegistry<>();
        TypeSerializerCollection serializers = Serializers.createDefaults();
        return new LoadedModels(
                loadCategory("symptoms", SymptomModelData.class, Symptom::new, data -> Stream.empty(), symptoms,
                        serializers),
                loadCategory("diseases", DiseaseModelData.class, data -> new Disease(symptoms, data),
                        data -> unknown("symptom", symptoms, data.symptoms().stream().map(SymptomData::id)),
                        diseases, serializers),
                loadCategory("treatments", TreatmentModelData.class,
                        data -> new Treatment(diseases, symptoms, data),
                        data -> Stream.concat(
                                unknown("disease", diseases, data.curableDiseases().stream()),
                                unknown("symptom", symptoms, data.sideEffects().stream().map(SideEffectData::symptomId))),
                        new GameModelRegistry<>(), serializers),
                loadCategory("vaccines", VaccineModelData.class,
                        data -> new Vaccine(diseases, data),
                        data -> unknown("disease", diseases, data.protectedDiseases().stream()),
                        new GameModelRegistry<>(), serializers));
    }

    private <T extends Identifiable, D> LoadedModels.@NotNull Category<T> loadCategory(
            @NotNull String folderName,
            @NotNull Class<D> dataClass,
            @NotNull Function<D, T> modelFactory,
            @NotNull Function<D, Stream<String>> unknownReferences,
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
                D data = YamlFiles.load(file, serializers).require(dataClass);
                registry.register(modelFactory.apply(data));
                // Not a failure: one broken file would otherwise take down every file that mentions it.
                unknownReferences.apply(data).forEach(unknown -> this.logger.warning(
                        folderName + "/" + file.getFileName() + " names an unknown " + unknown));
            } catch (IOException | RuntimeException ex) {
                complete = false;
                this.logger.log(Level.WARNING, "Failed to load " + folderName + "/" + file.getFileName(), ex);
            }
        }
        return new LoadedModels.Category<>(List.copyOf(registry.values()), complete);
    }

    private static @NotNull Stream<String> unknown(@NotNull String kind, @NotNull GameModelRegistry<?> registry,
                                                   @NotNull Stream<String> ids) {
        return ids.filter(id -> registry.getFor(id).isEmpty()).map(id -> kind + " '" + id + "'");
    }

    private static @NotNull List<Path> modelFiles(@NotNull Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(GameModelLoader::isModelFile)
                    .sorted()
                    .toList();
        }
    }

    /**
     * Only YAML files are models. A backup, a readme or a file such as .DS_Store must not fail a load, which would
     * refuse a reload.
     */
    private static boolean isModelFile(@NotNull Path file) {
        String name = file.getFileName().toString();
        String lowerCase = name.toLowerCase(Locale.ROOT);
        return !name.startsWith(".") && (lowerCase.endsWith(".yml") || lowerCase.endsWith(".yaml"));
    }
}
