/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.google.common.util.concurrent.ThreadFactoryBuilder
 *  org.bukkit.Bukkit
 *  org.bukkit.plugin.Plugin
 */
package tr.zeltuv.democracy.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.bukkit.Bukkit;
import tr.zeltuv.democracy.DiseasePlugin;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Threads {
    private static final DiseasePlugin PLUGIN = DiseasePlugin.get();
    private static ExecutorService executor;
    private static boolean shutdown;

    static {
        shutdown = false;
    }

    public static void init() {
        executor = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors(), 2),
                new ThreadFactoryBuilder().setNameFormat("DemocracyHealth Database Thread %d").build());
    }

    public static void executeData(Runnable runnable) {
        if (shutdown) {
            return;
        }
        executor.execute(runnable);
    }

    public static <T> T getData(RunnableReturn<T> runnable) {
        if (shutdown) {
            return null;
        }
        return CompletableFuture.supplyAsync(runnable::run, executor).join();
    }

    public static void close() {
        try {
            shutdown = true;
            PLUGIN.getLogger().info("Shutting down database executor now...");
            Threads.shutdownAndAwaitTermination();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void shutdownAndAwaitTermination() {
        executor.shutdown();
        try {
            if (executor.awaitTermination(60L, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(60L, TimeUnit.SECONDS)) {
                    PLUGIN.getLogger().severe("Pool did not terminate!");
                }
            }
        } catch (InterruptedException ie) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(PLUGIN, runnable);
    }

    public interface RunnableReturn<T> {
        T run();
    }
}

