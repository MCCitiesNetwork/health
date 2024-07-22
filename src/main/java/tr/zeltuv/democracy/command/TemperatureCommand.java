package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.Command;
import org.incendo.cloud.bean.CommandBean;
import org.incendo.cloud.bean.CommandProperties;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public class TemperatureCommand<C> extends CommandBean<C> {

    private static final CloudKey<Player> KEY_PLAYER = CloudKey.of("player", Player.class);

    private final PlayerManager playerManager;

    public TemperatureCommand(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    protected @NonNull CommandProperties properties() {
        return CommandProperties.of("temperature");
    }

    @Override
    protected Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("temperature")
                .permission("democracyhealth.user.symptoms")
                .required(KEY_PLAYER, PlayerParser.playerParser())
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(context.get(KEY_PLAYER));
        if (onlinePlayer == null) {
            return;
        }
        String temperature = CommandUtil.formatTemperature(onlinePlayer.getTemperature());
        Component symptomsHeader = Component.text("messages.symptoms-header");
        Component symptomsList = CommandUtil.buildSymptomListMessage(onlinePlayer.flattenSymptoms());
        Component temperatureMsg = Component.text("messages.temperature")
                .replaceText(builder -> builder.matchLiteral("%temp%").replacement(temperature));
        Component message = symptomsHeader.append(symptomsList).append(temperatureMsg);
        sender.sendMessage(message);
    }
}
