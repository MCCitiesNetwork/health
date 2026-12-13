package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Resolves a Nexo item id to the treatment or vaccine it represents. Both the hotbar hint and the
 * interaction handling need this rule, so it lives here rather than in either listener.
 */
public final class NexoItemLookup {

    private NexoItemLookup() {
    }

    @NotNull
    public static Optional<ItemTreatment> treatmentFor(
            @NotNull GameModelRegistry<Treatment> registry, @NotNull String nexoId) {
        return registry.values().stream()
                .filter(ItemTreatment.class::isInstance)
                .map(ItemTreatment.class::cast)
                .filter(treatment -> treatment.data().nexoId().equals(nexoId))
                .findFirst();
    }

    @NotNull
    public static Optional<Vaccine> vaccineFor(
            @NotNull GameModelRegistry<Vaccine> registry, @NotNull String nexoId) {
        return registry.values().stream()
                .filter(vaccine -> vaccine.data().nexoId().equals(nexoId))
                .findFirst();
    }
}
