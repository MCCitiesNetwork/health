package com.minecraftcitiesnetwork.health.command.util;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.CommandExecutionException;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import org.jetbrains.annotations.NotNull;


public class PlayerFlagUtil {

    private PlayerFlagUtil() {

    }

    @NotNull
    public static Player getOrParsePlayer(
            @NotNull CommandContext<?> context,
            @NotNull CommandSender sender,
            @NotNull CommandFlag<Player> playerFlag,
            @NotNull MessageContainer messageContainer
    ) {
        if (context.flags().contains(playerFlag)) {
            return context.flags().get(playerFlag);
        }
        if (sender instanceof Player player) {
            return player;
        }
        sender.sendMessage(messageContainer.prefixedMessageFor("command.specify-player"));
        throw new CommandExecutionException(new IllegalStateException("Console must specify a player"), context);
    }

}
