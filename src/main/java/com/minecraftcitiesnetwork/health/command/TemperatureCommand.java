package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.command.util.PlayerFlagUtil;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class TemperatureCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission(Permissions.TEMPERATURE_OTHERS)
            .build();

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    public TemperatureCommand(@NotNull PlayerManager playerManager, @NotNull MessageContainer messageContainer) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("temperature")
                .permission(Permissions.TEMPERATURE)
                .flag(FLAG_PLAYER)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Player player = PlayerFlagUtil.getOrParsePlayer(context, sender, FLAG_PLAYER, this.messageContainer);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, sender);
            return;
        }
        double raw = onlinePlayer.getTemperature();
        Temperature settings = this.playerManager.pluginConfiguration().root().temperature();
        String key = switch (settings.bandFor(raw)) {
            case COLD -> "temperature.line.cold";
            case HOT -> "temperature.line.hot";
            case NORMAL -> "temperature.line.normal";
        };
        Component line = this.messageContainer.prefixedTemplate(key,
                Placeholder.component("subject",
                        CommandUtil.possessiveSubject(this.messageContainer, sender, player)),
                Placeholder.unparsed("temp", CommandUtil.formatTemperature(raw)));
        sender.sendMessage(line);
    }
}
