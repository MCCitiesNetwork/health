package com.minecraftcitiesnetwork.health.utils.store;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class KeyValueStore {

    private final Map<TypedKey<?>, Object> values = new HashMap<>();

    @NotNull
    @SuppressWarnings("unchecked")
    public <T> Optional<T> value(@NotNull TypedKey<T> key) {
        return Optional.ofNullable((T) this.values.get(key));
    }

    @NotNull
    @SuppressWarnings("unchecked")
    public <T> T getOrCreate(@NotNull TypedKey<T> key, @NotNull Supplier<T> supplier) {
        return (T) this.values.computeIfAbsent(key, unused -> supplier.get());
    }

    public <T> void value(@NotNull TypedKey<T> key, @NotNull T value) {
        this.values.put(key, value);
    }

    public void remove(@NotNull TypedKey<?> key) {
        this.values.remove(key);
    }

    public void clear() {
        this.values.clear();
    }
}
