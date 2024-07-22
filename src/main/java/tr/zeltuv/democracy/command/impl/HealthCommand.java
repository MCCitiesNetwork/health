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
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.configuration.Configuration;

import javax.annotation.Nonnull;

public class HealthCommand implements ICommand {

    private final PlayerManager playerManager;

    public HealthCommand(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public String getCommandName() {
        return "health";
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            return;
        }
        if (!sender.hasPermission(Configuration.CONFIGURATION.getString("permissions.health"))) {
            sender.sendMessage(Configuration.message("no-perm", true));
            return;
        }
        if (args.length != 0) {
            sender.sendMessage(Configuration.message("health-usage", true));
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        for (String s : onlinePlayer.getHealthCheckMessage()) {
            sender.sendMessage(s);
        }
    }
}

