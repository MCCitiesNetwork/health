package com.minecraftcitiesnetwork.health.utils.registry;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SimpleRegistry<T extends Identifiable> implements GameModelRegistry<T> {

    private final Map<String, T> items = new HashMap<>();

    private final String registryName;

    public SimpleRegistry(@Nonnull String registryName) {
        this.registryName = registryName;
    }

    @NotNull
    @Override
    public String name() {
        return this.registryName;
    }

    @Override
    public void register(@Nonnull T item) {
        if (this.items.containsKey(item.id())) {
            throw new IllegalArgumentException("[" + this.registryName + "] Already registered: " + item.id());
        }
        this.items.put(item.id(), item);
    }

    @Override
    @Nonnull
    public Optional<T> getFor(@Nonnull String id) {
        return Optional.ofNullable(this.items.get(id));
    }

    @Override
    public boolean isRegistered(@Nonnull String id) {
        return this.items.containsKey(id);
    }

    @Override
    @Nonnull
    public Set<String> ids() {
        return Collections.unmodifiableSet(this.items.keySet());
    }

    @Override
    @Nonnull
    public Collection<T> values() {
        return Collections.unmodifiableCollection(this.items.values());
    }

    @Override
    public void clear() {
        this.items.clear();
    }
}
