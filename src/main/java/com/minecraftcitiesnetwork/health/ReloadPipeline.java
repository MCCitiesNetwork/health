package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

/**
 * Loads a complete new state off the main thread, then applies it on the main thread. When loading
 * fails nothing is applied, so the state in use stays whole.
 */
final class ReloadPipeline<S> {

    private final Callable<S> loader;
    private final Consumer<S> applier;
    private final DatabaseExecutor databaseExecutor;

    @Nullable
    private CompletableFuture<Void> inProgress;

    ReloadPipeline(@NotNull Callable<S> loader, @NotNull Consumer<S> applier,
                   @NotNull DatabaseExecutor databaseExecutor) {
        this.loader = loader;
        this.applier = applier;
        this.databaseExecutor = databaseExecutor;
    }

    /** @return completes once the new state is in use, or fails if it is not. A call during a reload joins it. */
    synchronized @NotNull CompletableFuture<Void> run() {
        if (this.inProgress != null && !this.inProgress.isDone()) {
            return this.inProgress;
        }
        this.inProgress = this.databaseExecutor.load(this::load, this.applier, "Reload failed");
        return this.inProgress;
    }

    private @NotNull S load() {
        try {
            return this.loader.call();
        } catch (Exception ex) {
            throw new CompletionException(ex);
        }
    }
}
