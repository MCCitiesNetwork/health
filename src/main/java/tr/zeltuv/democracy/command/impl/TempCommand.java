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
import tr.zeltuv.democracy.utils.Utils;

public class TempCommand
implements ICommand {
    @Override
    public String getCommandName() {
        return "temp";
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return;
        }
        if (!sender.hasPermission(Configuration.CONFIGURATION.getString("permissions.temp"))) {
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
        player.sendMessage(Configuration.getMessage("temperature-message", true).replace("%temp%", Utils.format(onlinePlayer.getTemperature())));
    }
}

