package com.minecraftcitiesnetwork.health.utils;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;

/** Runs the commands operators write into their model files. */
public final class ConsoleCommands {

    private ConsoleCommands() {
    }

    /** @param placeholders text to look for in each command, with what to put in its place */
    public static void run(@NotNull Collection<String> commands, @NotNull Map<String, String> placeholders) {
        for (String command : commands) {
            String filled = command;
            for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
                filled = filled.replace(placeholder.getKey(), placeholder.getValue());
            }
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), filled);
        }
    }
}
