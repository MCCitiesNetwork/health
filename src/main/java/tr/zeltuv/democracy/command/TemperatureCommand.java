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

public class TemperatureCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CloudKey<Player> KEY_PLAYER = CloudKey.of("player", Player.class);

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
                .required(KEY_PLAYER, PlayerParser.playerParser())
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(context.get(KEY_PLAYER));
        if (onlinePlayer == null) {
            return;
        }
        String temperature = CommandUtil.formatTemperature(onlinePlayer.getTemperature());
        Component symptomsHeader = Component.text("messages.symptoms-header");
        Component symptomsList = CommandUtil.buildListMessage(
                this.messageContainer,
                CommandUtil::buildDetailedSymptomMessage,
                onlinePlayer.flattenSymptoms()
        );
        sender.sendMessage(symptomsHeader.append(symptomsList));
        Component temperatureMsg = this.messageContainer.messageFor("messages.temperature-display")
                .replaceText(builder -> builder.matchLiteral("%temp%").replacement(temperature));
        Component message = symptomsHeader.append(symptomsList).append(temperatureMsg);
        sender.sendMessage(message);
    }
}
