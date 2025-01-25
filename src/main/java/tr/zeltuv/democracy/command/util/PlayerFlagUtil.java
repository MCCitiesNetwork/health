package tr.zeltuv.democracy.command.util;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.CommandExecutionException;
import org.incendo.cloud.parser.flag.CommandFlag;

import javax.annotation.Nonnull;

public class PlayerFlagUtil {

    private PlayerFlagUtil() {

    }

    @Nonnull
    public static Player getOrParsePlayer(
            @Nonnull CommandContext<?> context,
            @Nonnull CommandSender sender,
            @Nonnull CommandFlag<Player> playerFlag
    ) {
        if (context.flags().contains(playerFlag)) {
            return context.flags().get(playerFlag);
        }
        if (sender instanceof Player player) {
            return player;
        }
        sender.sendMessage("Please specify a player");
        throw new CommandExecutionException(new IllegalStateException("Please specify a player"), context);
    }

}
