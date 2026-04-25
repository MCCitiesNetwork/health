package com.minecraftcitiesnetwork.health.command.util;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.CommandExecutionException;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;

import javax.annotation.Nonnull;

public class PlayerFlagUtil {

    private PlayerFlagUtil() {

    }

    @Nonnull
    public static Player getOrParsePlayer(
            @Nonnull CommandContext<?> context,
            @Nonnull CommandSender sender,
            @Nonnull CommandFlag<Player> playerFlag,
            @Nonnull MessageContainer messageContainer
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
