package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.command.util.PlayerTarget;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class TemperatureCommand implements CloudCommand {


    private final PluginConfiguration pluginConfiguration;
    private final MessageContainer messageContainer;
    private final PlayerTarget target;

    public TemperatureCommand(@NotNull PluginConfiguration pluginConfiguration, @NotNull PlayerManager playerManager,
                              @NotNull MessageContainer messageContainer) {
        this.pluginConfiguration = pluginConfiguration;
        this.messageContainer = messageContainer;
        this.target = new PlayerTarget(Permissions.TEMPERATURE_OTHERS, playerManager, messageContainer);
    }

    @Override
    public Command.Builder<CommandSourceStack> configure(Command.Builder<CommandSourceStack> builder) {
        return builder.literal("temperature")
                .permission(Permissions.TEMPERATURE)
                .flag(this.target.flag())
                .handler(context -> this.target.resolve(context).ifPresent(player -> show(context, player)));
    }

    private void show(@NotNull CommandContext<CommandSourceStack> context, @NotNull OnlinePlayer onlinePlayer) {
        CommandSender sender = context.sender().getSender();
        double raw = onlinePlayer.getTemperature();
        Temperature settings = this.pluginConfiguration.root().temperature();
        String key = switch (settings.bandFor(raw)) {
            case COLD -> "temperature.line.cold";
            case HOT -> "temperature.line.hot";
            case NORMAL -> "temperature.line.normal";
        };
        Component line = this.messageContainer.prefixedTemplate(key,
                Placeholder.component("subject",
                        CommandUtil.possessiveSubject(this.messageContainer, sender, onlinePlayer.getPlayer())),
                Placeholder.unparsed("temp", CommandUtil.formatTemperature(raw)));
        sender.sendMessage(line);
    }
}
