/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.disease.model.action;

import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class CommandAction extends Action {
    private final List<String> commands;

    public CommandAction(int interval, List<String> commands) {
        super(ActionType.COMMAND, interval);
        this.commands = List.copyOf(commands);
    }

    @Override
    public void apply(Player player) {
        for (String command : this.commands) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    command.replace("%player%", player.getName()));
        }
    }

    @Override
    public void remove(Player player) {
    }

    public List<String> getCommands() {
        return this.commands;
    }
}

