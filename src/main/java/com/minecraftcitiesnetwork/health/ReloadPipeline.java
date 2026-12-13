package com.minecraftcitiesnetwork.health;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads a complete new state off the main thread, then applies it on the main thread. When loading
 * fails nothing is applied, so the state in use stays whole.
 */
final class ReloadPipeline<S> {

    private final Callable<S> loader;
    private final Consumer<S> applier;
    private final Executor ioExecutor;
    private final Executor mainThreadExecutor;
    private final Logger logger;

    @Nullable
    private CompletableFuture<Void> inProgress;

    ReloadPipeline(@NotNull Callable<S> loader, @NotNull Consumer<S> applier, @NotNull Executor ioExecutor,
                   @NotNull Executor mainThreadExecutor, @NotNull Logger logger) {
        this.loader = loader;
        this.applier = applier;
        this.ioExecutor = ioExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.logger = logger;
    }

    /** @return completes once the new state is in use, or fails if it is not. A call during a reload joins it. */
    synchronized @NotNull CompletableFuture<Void> run() {
        if (this.inProgress != null && !this.inProgress.isDone()) {
            return this.inProgress;
        }
        this.inProgress = CompletableFuture.supplyAsync(this::load, this.ioExecutor)
                .thenAcceptAsync(this.applier, this.mainThreadExecutor)
                .whenComplete((unused, exception) -> {
                    if (exception != null) {
                        this.logger.log(Level.SEVERE, "Reload failed", exception);
                    }
                });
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
