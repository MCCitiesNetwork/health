package com.minecraftcitiesnetwork.health.utils.registry;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/** The models of one kind, by id. */
public final class GameModelRegistry<T extends Identifiable> {

    private final Map<String, T> items = new HashMap<>();

    public void register(@NotNull T item) {
        if (this.items.containsKey(item.id())) {
            throw new IllegalArgumentException("Already registered: " + item.id());
        }
        this.items.put(item.id(), item);
    }

    @NotNull
    public Optional<T> getFor(@NotNull String id) {
        return Optional.ofNullable(this.items.get(id));
    }

    @NotNull
    public Set<String> ids() {
        return Collections.unmodifiableSet(this.items.keySet());
    }

    @NotNull
    public Collection<T> values() {
        return Collections.unmodifiableCollection(this.items.values());
    }

    /** The models with these ids. An id without a model is left out. */
    @NotNull
    public Stream<T> mapIds(@NotNull Collection<String> ids) {
        return ids.stream().map(this.items::get).filter(Objects::nonNull);
    }

    public void clear() {
        this.items.clear();
    }
}
