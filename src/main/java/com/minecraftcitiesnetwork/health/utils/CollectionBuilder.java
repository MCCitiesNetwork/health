package com.minecraftcitiesnetwork.health.utils;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class CollectionBuilder<T> {

    private final List<T> elements = new ArrayList<>();

    @NotNull
    public CollectionBuilder<T> with(@NotNull T element) {
        this.elements.add(element);
        return this;
    }

    @NotNull
    public CollectionBuilder<T> withAll(@NotNull Collection<T> elements) {
        this.elements.addAll(elements);
        return this;
    }

    @NotNull
    public CollectionBuilder<T> withAll(@NotNull T... elements) {
        return withAll(Arrays.asList(elements));
    }

    @NotNull
    public List<T> toList() {
        return List.copyOf(this.elements);
    }

    @NotNull
    public Set<T> toSet() {
        return Set.copyOf(this.elements);
    }

}
