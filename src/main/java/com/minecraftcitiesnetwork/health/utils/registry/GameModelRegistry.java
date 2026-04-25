package com.minecraftcitiesnetwork.health.utils.registry;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public interface GameModelRegistry<T extends Identifiable> {

    @Nonnull String name();

    void register(@Nonnull T item);

    @Nonnull
    Optional<T> getFor(@Nonnull String id);

    default <K extends T> Optional<K> getTyped(@Nonnull String id, @Nonnull Class<K> type) {
        return getFor(id).filter(type::isInstance).map(type::cast);
    }

    boolean isRegistered(@Nonnull String id);

    @Nonnull
    Set<String> ids();

    @Nonnull
    Collection<T> values();

    default Stream<T> mapIds(@Nonnull Collection<String> ids) {
        return ids.stream().map(this::getFor).filter(Optional::isPresent).map(Optional::get);
    }

    void clear();
}
