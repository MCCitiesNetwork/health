package com.minecraftcitiesnetwork.health.disease.infection;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/** The last item a player ate. {@code nexoId} is null for an item that is not a Nexo item. */
public record ConsumedItem(@NotNull Material type, @Nullable String nexoId) {
}
