package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Optional;

/**
 * Resolves a Nexo item id to the treatment or vaccine it represents. Both the hotbar hint and the
 * interaction handling need this rule, so it lives here rather than in either listener.
 */
public final class NexoItemLookup {

    private NexoItemLookup() {
    }

    @Nonnull
    public static Optional<ItemTreatment> treatmentFor(
            @Nonnull GameModelRegistry<Treatment> registry, @Nonnull String nexoId) {
        return registry.values().stream()
                .filter(ItemTreatment.class::isInstance)
                .map(ItemTreatment.class::cast)
                .filter(treatment -> treatment.data().nexoId().equals(nexoId))
                .findFirst();
    }

    @Nonnull
    public static Optional<Vaccine> vaccineFor(
            @Nonnull GameModelRegistry<Vaccine> registry, @Nonnull String nexoId) {
        return registry.values().stream()
                .filter(vaccine -> vaccine.data().nexoId().equals(nexoId))
                .findFirst();
    }
}
