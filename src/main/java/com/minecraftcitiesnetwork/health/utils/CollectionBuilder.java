package com.minecraftcitiesnetwork.health.utils;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class CollectionBuilder<T> {

    private final List<T> elements = new ArrayList<>();

    @Nonnull
    public CollectionBuilder<T> with(@Nonnull T element) {
        this.elements.add(element);
        return this;
    }

    @Nonnull
    public CollectionBuilder<T> withAll(@Nonnull Collection<T> elements) {
        this.elements.addAll(elements);
        return this;
    }

    @Nonnull
    public CollectionBuilder<T> withAll(@Nonnull T... elements) {
        return withAll(Arrays.asList(elements));
    }

    @Nonnull
    public List<T> toList() {
        return List.copyOf(this.elements);
    }

    @Nonnull
    public Set<T> toSet() {
        return Set.copyOf(this.elements);
    }

}
