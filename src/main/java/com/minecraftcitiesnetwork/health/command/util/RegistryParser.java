package com.minecraftcitiesnetwork.health.command.util;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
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

public class RegistryParser<T extends Identifiable> implements ArgumentParser<CommandSourceStack, T>, BlockingSuggestionProvider.Strings<CommandSourceStack> {

    private final GameModelRegistry<T> registry;
    private final MessageContainer messageContainer;

    private RegistryParser(@NotNull GameModelRegistry<T> registry, @NotNull MessageContainer messageContainer) {
        this.registry = registry;
        this.messageContainer = messageContainer;
    }

    public static <T extends Identifiable> ParserDescriptor<CommandSourceStack, T> registryParser(
            @NotNull Class<T> type,
            @NotNull GameModelRegistry<T> registry,
            @NotNull MessageContainer messageContainer
    ) {
        return ParserDescriptor.of(new RegistryParser<>(registry, messageContainer), type);
    }

    @Override
    public @NonNull ArgumentParseResult<@NonNull T> parse(
            @NonNull CommandContext<@NonNull CommandSourceStack> commandContext,
            @NonNull CommandInput commandInput
    ) {
        String id = commandInput.peekString();
        Optional<T> optional = this.registry.getFor(id);
        if (optional.isPresent()) {
            // Need to consume the string
            commandInput.readString();
        }
        return optional.map(ArgumentParseResult::success)
                .orElseGet(() -> ArgumentParseResult.failure(new IllegalArgumentException(
                        this.messageContainer.plaintextTemplate("command.unknown-id", Placeholder.unparsed("id", id)))));
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(@NonNull CommandContext<CommandSourceStack> commandContext,
                                                                @NonNull CommandInput input) {
        String rawInput = input.peekString();
        return this.registry.ids().stream()
                .filter(id -> id.startsWith(rawInput))
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
