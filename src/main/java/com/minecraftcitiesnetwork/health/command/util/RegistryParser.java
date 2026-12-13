package com.minecraftcitiesnetwork.health.command.util;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Optional;

public class RegistryParser<C, T extends Identifiable> implements ArgumentParser<C, T>, BlockingSuggestionProvider.Strings<C> {

    private final GameModelRegistry<T> registry;

    public RegistryParser(@NotNull GameModelRegistry<T> registry) {
        this.registry = registry;
    }

    public static <C, T extends Identifiable> ParserDescriptor<C, T> registryParser(
            @NotNull Class<T> type,
            @NotNull GameModelRegistry<T> registry
    ) {
        return ParserDescriptor.of(new RegistryParser<>(registry), type);
    }

    @Override
    public @NonNull ArgumentParseResult<@NonNull T> parse(
            @NonNull CommandContext<@NonNull C> commandContext,
            @NonNull CommandInput commandInput
    ) {
        String id = commandInput.peekString();
        Optional<T> optional = this.registry.getFor(id);
        if (optional.isPresent()) {
            // Need to consume the string
            commandInput.readString();
        }
        return optional.map(ArgumentParseResult::success)
                .orElseGet(() -> ArgumentParseResult.failure(new IllegalArgumentException(id + " not found in registry: " + registry.name())));
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(@NonNull CommandContext<C> commandContext,
                                                                @NonNull CommandInput input) {
        String rawInput = input.peekString();
        return this.registry.ids().stream()
                .filter(id -> id.startsWith(rawInput))
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
