package com.minecraftcitiesnetwork.health.disease.infection;

import org.bukkit.Material;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** The last item a player ate. {@code nexoId} is null for an item that is not a Nexo item. */
public record ConsumedItem(@Nonnull Material type, @Nullable String nexoId) {
}
