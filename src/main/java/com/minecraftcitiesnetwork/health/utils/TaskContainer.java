package com.minecraftcitiesnetwork.health.utils;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class TaskContainer {

    private final Plugin plugin;
    private final BukkitScheduler scheduler;

    private final List<BukkitTask> tasks = new ArrayList<>();

    public TaskContainer(@NotNull Plugin plugin) {
        this.plugin = plugin;
        this.scheduler = plugin.getServer().getScheduler();
    }

    @NotNull
    public BukkitTask scheduleRepeatingTask(@NotNull Runnable toRun, long intervalTicks) {
        BukkitTask task = this.scheduler.runTaskTimer(this.plugin, toRun, intervalTicks, intervalTicks);
        this.tasks.add(task);
        return task;
    }

    public BukkitTask scheduleTask(@NotNull Runnable toRun, long ticks) {
        BukkitTask task = this.scheduler.runTaskLater(this.plugin, toRun, ticks);
        this.tasks.add(task);
        return task;
    }

    public void shutdownTasks() {
        for (BukkitTask task : this.tasks) {
            if (!task.isCancelled()) {
                task.cancel();
            }
        }
        this.tasks.clear();
    }

}
