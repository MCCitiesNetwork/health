package com.minecraftcitiesnetwork.health.utils.store;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;


public record TypedKey<T>(@NotNull Class<T> type, @NotNull Key key) {


}
