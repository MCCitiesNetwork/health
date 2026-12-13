package com.minecraftcitiesnetwork.health.utils.registry;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SimpleRegistry<T extends Identifiable> implements GameModelRegistry<T> {

    private final Map<String, T> items = new HashMap<>();

    private final String registryName;

    public SimpleRegistry(@NotNull String registryName) {
        this.registryName = registryName;
    }

    @NotNull
    @Override
    public String name() {
        return this.registryName;
    }

    @Override
    public void register(@NotNull T item) {
        if (this.items.containsKey(item.id())) {
            throw new IllegalArgumentException("[" + this.registryName + "] Already registered: " + item.id());
        }
        this.items.put(item.id(), item);
    }

    @Override
    @NotNull
    public Optional<T> getFor(@NotNull String id) {
        return Optional.ofNullable(this.items.get(id));
    }

    @Override
    public boolean isRegistered(@NotNull String id) {
        return this.items.containsKey(id);
    }

    @Override
    @NotNull
    public Set<String> ids() {
        return Collections.unmodifiableSet(this.items.keySet());
    }

    @Override
    @NotNull
    public Collection<T> values() {
        return Collections.unmodifiableCollection(this.items.values());
    }

    @Override
    public void clear() {
        this.items.clear();
    }
}
