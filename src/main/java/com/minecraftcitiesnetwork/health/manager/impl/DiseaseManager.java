package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.disease.Administerable;
import java.util.stream.Stream;
import java.util.Optional;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;


/** Holds the game models in use. */
public class DiseaseManager {

    private final GameModelRegistry<Treatment> treatmentRegistry = new GameModelRegistry<>();
    private final GameModelRegistry<Disease> diseaseRegistry = new GameModelRegistry<>();
    private final GameModelRegistry<Symptom> symptomRegistry = new GameModelRegistry<>();
    private final GameModelRegistry<Vaccine> vaccineRegistry = new GameModelRegistry<>();
    private boolean treatmentsSafeToPrune;

    /** Replaces every model in use. */
    public void apply(@NotNull LoadedModels models) {
        replaceAll(this.symptomRegistry, models.symptoms());
        replaceAll(this.diseaseRegistry, models.diseases());
        replaceAll(this.treatmentRegistry, models.treatments());
        replaceAll(this.vaccineRegistry, models.vaccines());
        this.treatmentsSafeToPrune = models.treatments().safeToPrune();
    }

    /**
     * Whether a treatment missing from the registry was removed from the files. Otherwise its file may only have
     * failed to load.
     */
    public boolean treatmentsSafeToPrune() {
        return this.treatmentsSafeToPrune;
    }

    private static <T extends Identifiable> void replaceAll(@NotNull GameModelRegistry<T> registry,
                                                            @NotNull LoadedModels.Category<T> category) {
        registry.clear();
        category.models().forEach(registry::register);
    }

    @NotNull
    public GameModelRegistry<Treatment> treatmentRegistry() {
        return this.treatmentRegistry;
    }

    @NotNull
    public GameModelRegistry<Disease> diseaseRegistry() {
        return this.diseaseRegistry;
    }

    @NotNull
    public GameModelRegistry<Symptom> symptomRegistry() {
        return this.symptomRegistry;
    }

    @NotNull
    public GameModelRegistry<Vaccine> vaccineRegistry() {
        return this.vaccineRegistry;
    }

    /** The treatment, or otherwise the vaccine, that a Nexo item stands for. */
    @NotNull
    public Optional<Administerable> administerableFor(@NotNull String nexoId) {
        return Stream.<Administerable>concat(this.treatmentRegistry.values().stream(), this.vaccineRegistry.values().stream())
                .filter(model -> model.nexoId().equals(nexoId))
                .findFirst();
    }
}
