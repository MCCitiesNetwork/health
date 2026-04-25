/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.google.common.util.concurrent.ThreadFactoryBuilder
 *  org.bukkit.Bukkit
 *  org.bukkit.plugin.Plugin
 */
package com.minecraftcitiesnetwork.health.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import javax.annotation.Nonnull;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ExecutorUtil {

    private final Plugin plugin;
    private final ExecutorService executor;
    private volatile boolean shutdown = false;

    public ExecutorUtil(@Nonnull Plugin plugin) {
        this.plugin = plugin;
        this.executor = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors(), 2),
                new ThreadFactoryBuilder().setNameFormat("Health Database Thread %d").build());
    }

    public void executeData(Runnable runnable) {
        if (shutdown) {
            return;
        }
        executor.execute(runnable);
    }

    @Nonnull
    public CompletableFuture<Void> runAsync(@Nonnull CallableAsRunnable runnable) {
        return runAsync(() -> {
            runnable.run();
            return null;
        });
    }

    @Nonnull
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

    public void close() {
        try {
            shutdown = true;
            this.plugin.getLogger().info("Shutting down database executor now...");
            shutdownAndAwaitTermination();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void shutdownAndAwaitTermination() {
        this.executor.shutdown();
        try {
            if (this.executor.awaitTermination(60L, TimeUnit.SECONDS)) {
                this.executor.shutdownNow();
                if (!this.executor.awaitTermination(60L, TimeUnit.SECONDS)) {
                    this.plugin.getLogger().severe("Pool did not terminate!");
                }
            }
        } catch (InterruptedException ie) {
            this.executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(this.plugin, runnable);
    }

    public interface CallableAsRunnable {
        void run() throws Exception;
    }
}

