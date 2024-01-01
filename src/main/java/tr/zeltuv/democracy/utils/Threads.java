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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.DiseasePlugin;

public class Threads {
    private static final DiseasePlugin plugin = DiseasePlugin.get();
    private static ExecutorService databaseExecutor;
    private static boolean shutdown;

    public static void init() {
        databaseExecutor = Executors.newFixedThreadPool(Math.max(1, Bukkit.getMaxPlayers() / 20), new ThreadFactoryBuilder().setNameFormat("ModernHome Database Thread %d").build());
    }

    public static void executeData(Runnable runnable) {
        if (shutdown) {
            return;
        }
        databaseExecutor.execute(runnable);
    }

    public static <T> T getData(RunnableReturn<T> runnable) {
        if (shutdown) {
            return null;
        }
        return (T)CompletableFuture.supplyAsync(runnable::run, databaseExecutor).join();
    }

    public static void close() {
        try {
            shutdown = true;
            plugin.getLogger().info("Shutting down database executor now...");
            Threads.shutdownAndAwaitTermination();
        }
        catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void shutdownAndAwaitTermination() {
        databaseExecutor.shutdown();
        try {
            if (databaseExecutor.awaitTermination(60L, TimeUnit.SECONDS)) {
                databaseExecutor.shutdownNow();
                if (!databaseExecutor.awaitTermination(60L, TimeUnit.SECONDS)) {
                    plugin.getLogger().severe("Pool did not terminate!");
                }
            }
        }
        catch (InterruptedException ie) {
            databaseExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask((Plugin)plugin, runnable);
    }

    static {
        shutdown = false;
    }

    public static interface RunnableReturn<T> {
        public T run();
    }
}

