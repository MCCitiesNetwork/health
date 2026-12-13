/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package com.minecraftcitiesnetwork.health.disease.model.action;

import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class CommandAction extends Action {
    private final List<String> commands;

    public CommandAction(int interval, List<String> commands) {
        super(ActionType.COMMAND, interval);
        this.commands = List.copyOf(commands);
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        runCommands(Bukkit.getConsoleSender(), Map.of("%player%", onlinePlayer.getPlayer().getName()));
    }

    public void runCommands(CommandSender sender, Map<String, String> placeholders) {
        for (String command : this.commands) {
            Bukkit.dispatchCommand(sender, CommandUtil.doReplacements(command, placeholders));
        }
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
    }

    public List<String> getCommands() {
        return this.commands;
    }
}

