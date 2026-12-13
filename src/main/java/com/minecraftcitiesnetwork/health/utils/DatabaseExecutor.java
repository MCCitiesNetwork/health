package com.minecraftcitiesnetwork.health.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The one thread all database work runs on, so a join's load cannot overtake the save queued at that quit. */
public final class DatabaseExecutor implements Executor {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(
            new ThreadFactoryBuilder().setNameFormat("Health Database Thread %d").build());
    private final Executor mainThread;
    private final Logger logger;

    public DatabaseExecutor(@NotNull Executor mainThread, @NotNull Logger logger) {
        this.mainThread = mainThread;
        this.logger = logger;
    }

    /** @throws java.util.concurrent.RejectedExecutionException once closed */
    @Override
    public void execute(@NotNull Runnable work) {
        this.executor.execute(work);
    }

    /** Runs {@code work} on the database thread, logging {@code failure} if it throws. */
    @NotNull
    public CompletableFuture<Void> run(@NotNull Runnable work, @NotNull String failure) {
        return logFailure(CompletableFuture.runAsync(work, this), failure);
    }

    /** Reads on the database thread, then applies the result on the main thread. Logs {@code failure} if either throws. */
    @NotNull
    public <T> CompletableFuture<Void> load(@NotNull Supplier<T> read, @NotNull Consumer<T> apply,
                                            @NotNull String failure) {
        return logFailure(CompletableFuture.supplyAsync(read, this).thenAcceptAsync(apply, this.mainThread), failure);
    }

    @NotNull
    private CompletableFuture<Void> logFailure(@NotNull CompletableFuture<Void> work, @NotNull String failure) {
        return work.whenComplete((unused, exception) -> {
            if (exception != null) {
                this.logger.log(Level.SEVERE, failure, exception);
            }
        });
    }

    /**
     * Stops accepting work and waits for what is already queued, which includes player saves.
     *
     * @return whether everything queued finished within {@code timeout}
     */
    public boolean close(@NotNull Duration timeout) {
        this.executor.shutdown();
        try {
            if (this.executor.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                return true;
            }
            this.logger.severe("Database work did not finish within " + timeout.toSeconds()
                    + "s; abandoning " + this.executor.shutdownNow().size() + " queued task(s).");
        } catch (InterruptedException ex) {
            this.executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        return false;
    }
}
