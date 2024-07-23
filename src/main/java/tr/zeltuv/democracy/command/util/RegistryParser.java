package tr.zeltuv.democracy.command.util;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.Suggestion;
import org.incendo.cloud.suggestion.SuggestionProvider;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class RegistryParser<C, T extends Identifiable> implements ArgumentParser<C, T>, SuggestionProvider<C> {

    private final GameModelRegistry<T> registry;

    public RegistryParser(@Nonnull GameModelRegistry<T> registry) {
        this.registry = registry;
    }

    public static <C, T extends Identifiable> ParserDescriptor<C, T> registryParser(
            @Nonnull Class<T> type,
            @Nonnull GameModelRegistry<T> registry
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
            commandInput.readInput();
        }
        return optional.map(ArgumentParseResult::success)
                .orElseGet(() -> ArgumentParseResult.failure(new IllegalArgumentException(id + "Not found in registry: " + registry.name())));
    }

    @Override
    public @NonNull CompletableFuture<? extends @NonNull Iterable<? extends @NonNull Suggestion>> suggestionsFuture(
            @NonNull CommandContext<C> context,
            @NonNull CommandInput input
    ) {
        String rawInput = input.peekString();
        List<Suggestion> suggestions = this.registry.ids().stream()
                .filter(id -> id.startsWith(rawInput))
                .sorted(Comparator.naturalOrder())
                .map(Suggestion::suggestion)
                .toList();
        return CompletableFuture.completedFuture(suggestions);
    }
}
