package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public class SymptomsCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CloudKey<Player> KEY_PLAYER = CloudKey.of("player", Player.class);

    private final MessageContainer messageContainer;
    private final PlayerManager playerManager;

    public SymptomsCommand(@Nonnull MessageContainer messageContainer, @Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("symptoms")
                .permission("democracyhealth.user.symptoms")
                .required(KEY_PLAYER, PlayerParser.playerParser())
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(context.get(KEY_PLAYER));
        if (onlinePlayer == null) {
            return;
        }
        Component symptomsHeader = this.messageContainer.messageFor("messages.symptoms-header");
        Component symptomsList = CommandUtil.buildListMessage(
                this.messageContainer,
                CommandUtil::buildDetailedSymptomMessage,
                onlinePlayer.flattenSymptoms()
        );
        sender.sendMessage(symptomsHeader.append(symptomsList));
    }
}
