package com.minecraftcitiesnetwork.health.utils.model;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;

/** For types Health only ever reads: it never writes to an operator's files. */
public abstract class ReadOnlySerializer<T> implements TypeSerializer<T> {

    @Override
    public final void serialize(Type type, @Nullable T obj, ConfigurationNode node) {
        throw new UnsupportedOperationException("Health does not write " + type.getTypeName());
    }
}
