/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.command.impl;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.configuration.Configuration;

public class HealthCommand
implements ICommand {
    @Override
    public String getCommandName() {
        return "health";
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return;
        }
        if (!sender.hasPermission(Configuration.CONFIGURATION.getString("permissions.health"))) {
            sender.sendMessage(Configuration.getMessage("no-perm", true));
            return;
        }
        if (args.length != 0) {
            sender.sendMessage(Configuration.getMessage("health-usage", true));
            return;
        }
        Player player = (Player)sender;
        DiseasePlugin plugin = DiseasePlugin.get();
        OnlinePlayer onlinePlayer = plugin.userManager.getUsers().get(player);
        for (String s : onlinePlayer.getHealthCheckMessage()) {
            sender.sendMessage(s);
        }
    }
}

