/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.disease.model.action;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.command.util.CommandUtil;

public class CommandAction extends Action {
    private final List<String> commands;

    public CommandAction(int interval, List<String> commands) {
        super(ActionType.COMMAND, interval);
        this.commands = List.copyOf(commands);
    }

    @Override
    public void apply(Player player) {
       runCommands(Bukkit.getConsoleSender(), Map.of("%player%", player.getName()));
    }

    public void runCommands(CommandSender sender, Map<String, String> placeholders) {
        for (String command : this.commands) {
            Bukkit.dispatchCommand(sender, CommandUtil.doReplacements(command, placeholders));
        }
    }

    @Override
    public void remove(Player player) {
    }

    public List<String> getCommands() {
        return this.commands;
    }
}

