package com.minecraftcitiesnetwork.health.disease.model.action;

import com.minecraftcitiesnetwork.health.utils.ConsoleCommands;
import java.util.List;
import java.util.Map;

import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class CommandAction extends Action {
    private final List<String> commands;

    public CommandAction(int interval, List<String> commands) {
        super(interval);
        this.commands = List.copyOf(commands);
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        ConsoleCommands.run(this.commands, Map.of("%player%", onlinePlayer.getPlayer().getName()));
    }
}
