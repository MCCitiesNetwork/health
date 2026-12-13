package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Every game model read from the data folder, built but not yet in use. */
public record LoadedModels(
        @NotNull Category<Symptom> symptoms,
        @NotNull Category<Disease> diseases,
        @NotNull Category<Treatment> treatments,
        @NotNull Category<Vaccine> vaccines
) {

    /** Stands in when nothing could be read. Never safe to prune from. */
    public static @NotNull LoadedModels none() {
        return new LoadedModels(new Category<>(List.of(), false), new Category<>(List.of(), false),
                new Category<>(List.of(), false), new Category<>(List.of(), false));
    }

    /** Whether every file in every category loaded. */
    public boolean complete() {
        return this.symptoms.complete() && this.diseases.complete()
                && this.treatments.complete() && this.vaccines.complete();
    }

    /**
     * @param complete whether every file in the folder loaded
     */
    public record Category<T extends Identifiable>(@NotNull List<T> models, boolean complete) {

        public Category {
            models = List.copyOf(models);
        }

        /**
         * Whether an id missing from {@link #models} was really removed by the operator. A file that
         * failed to load, or a folder that is empty or missing, looks the same as a removal, and
         * deleting a stored id also deletes every player's rows for it.
         */
        public boolean safeToPrune() {
            return this.complete && !this.models.isEmpty();
        }
    }
}
