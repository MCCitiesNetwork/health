package com.minecraftcitiesnetwork.health.utils.registry;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public interface GameModelRegistry<T extends Identifiable> {

    @NotNull String name();

    void register(@NotNull T item);

    @NotNull
    Optional<T> getFor(@NotNull String id);

    default <K extends T> Optional<K> getTyped(@NotNull String id, @NotNull Class<K> type) {
        return getFor(id).filter(type::isInstance).map(type::cast);
    }

    boolean isRegistered(@NotNull String id);

    @NotNull
    Set<String> ids();

    @NotNull
    Collection<T> values();

    default Stream<T> mapIds(@NotNull Collection<String> ids) {
        return ids.stream().map(this::getFor).filter(Optional::isPresent).map(Optional::get);
    }

    void clear();
}
