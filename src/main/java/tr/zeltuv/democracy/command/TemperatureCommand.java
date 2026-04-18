package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.command.util.PlayerFlagUtil;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public class TemperatureCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission("democracyhealth.user.symptoms.others")
            .build();

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    public TemperatureCommand(@Nonnull PlayerManager playerManager, @Nonnull MessageContainer messageContainer) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("temperature")
                .permission("democracyhealth.user.symptoms")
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
        String temperature = CommandUtil.formatTemperature(onlinePlayer.getTemperature());
        Component line = this.messageContainer.template("temperature.line",
                Placeholder.component("prefix", this.messageContainer.prefix()),
                Placeholder.component("subject", CommandUtil.possessiveSubject(sender, player)),
                Placeholder.unparsed("temp", temperature));
        sender.sendMessage(line);
    }
}
