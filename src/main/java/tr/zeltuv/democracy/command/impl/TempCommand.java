/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.command.impl;

import net.kyori.adventure.text.Component;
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
        if (!(sender instanceof Player player)) {
            return;
        }
        if (!sender.hasPermission(Configuration.CONFIGURATION.getString("permissions.temp"))) {
            sender.sendMessage(Configuration.message("no-perm", true));
            return;
        }
        if (args.length != 0) {
            sender.sendMessage(Configuration.message("health-usage", true));
            return;
        }
        DiseasePlugin plugin = DiseasePlugin.get();
        OnlinePlayer onlinePlayer = plugin.userManager.getUsers().get(player);
        String temperature = Utils.format(onlinePlayer.getTemperature());
        Component message = Configuration.message("temperature-message", true)
                        .replaceText(b -> b.matchLiteral("%temp%").replacement(temperature));
        player.sendMessage(message);
    }
}

