package com.minecraftcitiesnetwork.health.utils.store;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

/** Names a value in a {@link KeyValueStore}. Two keys with the same name must have the same type. */
public record TypedKey<T>(@NotNull Key key) {
}
