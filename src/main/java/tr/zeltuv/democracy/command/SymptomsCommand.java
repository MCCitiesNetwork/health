package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.command.util.PlayerFlagUtil;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public class SymptomsCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission("democracyhealth.user.symptoms.others")
            .build();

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
                .flag(FLAG_PLAYER)
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Player player = PlayerFlagUtil.getOrParsePlayer(context, sender, FLAG_PLAYER);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        Component symptomsHeader = this.messageContainer.messageFor("messages.symptom-list.header");
        Component symptomsList = CommandUtil.buildListMessage(
                this.messageContainer,
                CommandUtil::buildDetailedSymptomMessage,
                onlinePlayer.flattenActiveSymptoms()
        );
        sender.sendMessage(symptomsHeader.append(symptomsList));
    }
}
