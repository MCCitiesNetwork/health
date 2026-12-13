package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

/** A model that players give themselves or each other by using a Nexo item. */
public sealed interface Administerable extends Identifiable permits Treatment, Vaccine {

    @NotNull
    String nexoId();

    boolean selfAdministerable();

    boolean administerableToOthers();
}
