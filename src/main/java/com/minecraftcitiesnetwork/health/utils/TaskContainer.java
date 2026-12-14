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
    private int waiting;

    public TaskContainer(@NotNull Plugin plugin) {
        this.plugin = plugin;
        this.scheduler = plugin.getServer().getScheduler();
    }

    public void scheduleRepeatingTask(@NotNull Runnable toRun, long intervalTicks) {
        this.tasks.add(this.scheduler.runTaskTimer(this.plugin, toRun, intervalTicks, intervalTicks));
    }

    public void scheduleTask(@NotNull Runnable toRun, long ticks) {
        this.waiting++;
        this.tasks.add(this.scheduler.runTaskLater(this.plugin, () -> {
            this.waiting--;
            toRun.run();
        }, ticks));
    }

    /** Whether a task from {@link #scheduleTask} has yet to run. */
    public boolean isWaiting() {
        return this.waiting > 0;
    }

    public void shutdownTasks() {
        this.tasks.forEach(BukkitTask::cancel);
        this.tasks.clear();
    }
}
