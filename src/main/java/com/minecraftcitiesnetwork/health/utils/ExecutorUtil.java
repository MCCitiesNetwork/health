package com.minecraftcitiesnetwork.health.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ExecutorUtil {

    private final Plugin plugin;
    private final ExecutorService executor;
    private volatile boolean shutdown = false;

    public ExecutorUtil(@NotNull Plugin plugin) {
        this.plugin = plugin;
        // One thread, so a join's load cannot overtake the save queued when that player quit.
        this.executor = Executors.newSingleThreadExecutor(
                new ThreadFactoryBuilder().setNameFormat("Health Database Thread %d").build());
    }

    @NotNull
    public CompletableFuture<Void> runAsync(@NotNull CallableAsRunnable runnable) {
        return runAsync(() -> {
            runnable.run();
            return null;
        });
    }

    @NotNull
    public <T> CompletableFuture<T> runAsync(Callable<T> supplier) {
        if (this.shutdown) {
            return CompletableFuture.failedFuture(new IllegalStateException("Executor shutdown"));
        }
        CompletableFuture<T> future = new CompletableFuture<>();
        this.executor.submit(() -> {
            try {
                T result = supplier.call();
                future.complete(result);
            } catch (Exception ex) {
                future.completeExceptionally(ex);
            }
        });
        return future;
    }

    /**
     * Stops accepting work and waits for what is already queued, which includes player saves.
     *
     * @return whether everything queued finished within {@code timeout}
     */
    public boolean close(@NotNull Duration timeout) {
        this.shutdown = true;
        this.executor.shutdown();
        try {
            if (this.executor.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                return true;
            }
            this.plugin.getLogger().severe("Database work did not finish within " + timeout.toSeconds()
                    + "s; abandoning " + this.executor.shutdownNow().size() + " queued task(s).");
        } catch (InterruptedException ex) {
            this.executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        return false;
    }

    /** The database thread, for APIs that take an {@link Executor}. Throws once closed. */
    @NotNull
    public Executor asyncExecutor() {
        return this.executor;
    }

    public void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(this.plugin, runnable);
    }

    public interface CallableAsRunnable {
        void run() throws Exception;
    }
}

