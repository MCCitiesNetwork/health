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
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.util.Collection;

public class VaccinesCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission("democracyhealth.user.vaccines.others")
            .build();

    private final MessageContainer messageContainer;
    private final PlayerManager playerManager;

    public VaccinesCommand(@Nonnull MessageContainer messageContainer, @Nonnull PlayerManager playerManager) {
        this.messageContainer = messageContainer;
        this.playerManager = playerManager;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("vaccines")
                .permission("democracyhealth.user.vaccines")
                .flag(FLAG_PLAYER)
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Player player = PlayerFlagUtil.getOrParsePlayer(context, sender, FLAG_PLAYER, this.messageContainer);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, sender);
            return;
        }
        Collection<Vaccine> vaccines = onlinePlayer.getVaccines().values();
        Component header = CommandUtil.playerTargetSectionHeader(this.messageContainer, sender, player,
                "messages.player-vaccines.header");
        Component vaccineList;
        if (vaccines.isEmpty()) {
            vaccineList = this.messageContainer.messageFor("messages.player-vaccines.none");
        } else {
            vaccineList = CommandUtil.buildListMessage(this.messageContainer, CommandUtil::buildVaccineListEntry, vaccines);
        }
        sender.sendMessage(header.appendNewline().append(vaccineList));
    }
}
