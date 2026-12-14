package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.TreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Models with only what a test is about. Each is named after its id. */
public final class TestModels {

    private TestModels() {
    }

    public static @NotNull Symptom symptom(@NotNull String id, @NotNull Action... actions) {
        return new Symptom(new SymptomModelData(id, Component.text(id), Component.text("message"), List.of(actions),
                List.of()));
    }

    public static @NotNull Disease disease(@NotNull String id) {
        return disease(id, null);
    }

    public static @NotNull Disease disease(@NotNull String id, @Nullable TransmissionData transmission) {
        return disease(id, transmission, List.of());
    }

    /** Whoever catches it gets all of {@code symptoms}. */
    public static @NotNull Disease diseaseWith(@NotNull String id, @NotNull Symptom... symptoms) {
        return disease(id, null, List.of(symptoms));
    }

    private static @NotNull Disease disease(@NotNull String id, @Nullable TransmissionData transmission,
                                            @NotNull List<Symptom> symptoms) {
        return new Disease(registry(symptoms.toArray(Symptom[]::new)), new DiseaseModelData(id, Component.text(id),
                Component.text("description"), Component.text("cured"), Component.text("infected"),
                new InfectionData(0, null, List.of()), transmission,
                symptoms.stream().map(symptom -> new SymptomData(symptom.id(), 100)).toList()));
    }

    public static @NotNull Vaccine vaccine(@NotNull String id, @NotNull Disease... protectsFrom) {
        return vaccine(id, 100, protectsFrom);
    }

    public static @NotNull Vaccine vaccine(@NotNull String id, double protectionRate,
                                           @NotNull Disease... protectsFrom) {
        return new Vaccine(registry(protectsFrom), new VaccineModelData(id, Component.text(id), "health:" + id,
                true, true, ids(protectsFrom), protectionRate, Duration.ofSeconds(100)));
    }

    public static @NotNull Treatment treatment(@NotNull String id, @NotNull Disease... cures) {
        return treatment(id, registry(), null, null, List.of(), cures);
    }

    /** A dose enters the bloodstream, and {@code lethalUnits} of it kill. */
    public static @NotNull Treatment drug(@NotNull String id, int lethalUnits) {
        return treatment(id, registry(), 0.5D, lethalUnits, List.of());
    }

    public static @NotNull Treatment treatment(@NotNull String id, @NotNull Symptom symptom,
                                               @NotNull SideEffectData sideEffect, @NotNull Disease... cures) {
        return treatment(id, registry(symptom), null, null, List.of(sideEffect), cures);
    }

    private static @NotNull Treatment treatment(@NotNull String id, @NotNull GameModelRegistry<Symptom> symptoms,
                                                @Nullable Double reduction,
                                                @Nullable Integer lethalUnits, @NotNull List<SideEffectData> sideEffects,
                                                @NotNull Disease... cures) {
        return new Treatment(registry(cures), symptoms, new TreatmentModelData(id, Component.text(id), "health:" + id,
                ids(cures), sideEffects, List.of(), true, true, reduction, lethalUnits, false, Map.of()));
    }

    @SafeVarargs
    private static <T extends Identifiable> @NotNull GameModelRegistry<T> registry(@NotNull T... models) {
        GameModelRegistry<T> registry = new GameModelRegistry<>();
        for (T model : models) {
            registry.register(model);
        }
        return registry;
    }

    private static @NotNull List<String> ids(@NotNull Disease... diseases) {
        return Arrays.stream(diseases).map(Disease::id).toList();
    }
}
