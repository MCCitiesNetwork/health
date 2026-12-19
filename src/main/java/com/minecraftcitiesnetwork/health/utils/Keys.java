package com.minecraftcitiesnetwork.health.utils;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.NotNull;


public class Keys {

    private static final String PLUGIN_NAMESPACE = "health";

    private Keys() {
        throw new IllegalStateException("Cannot instantiate static utility class");
    }

    public static Key create(@NotNull @KeyPattern.Value String value) {
        return Key.key(PLUGIN_NAMESPACE, value);
    }

}
