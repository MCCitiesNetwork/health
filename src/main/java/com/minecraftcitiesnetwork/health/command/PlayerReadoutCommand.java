package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.MessageProvider;
import com.minecraftcitiesnetwork.health.command.util.PlayerTarget;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.Function;

/**
 * Lists something about one player, such as their symptoms.
 *
 * @param noneKey shown in place of the list when there is nothing in it
 */
public record PlayerReadoutCommand<T>(
        @NotNull String name,
        @NotNull String permission,
        @NotNull PlayerTarget target,
        @NotNull MessageContainer messageContainer,
        @NotNull String headerKey,
        @NotNull String noneKey,
        @NotNull Function<OnlinePlayer, Collection<T>> elements,
        @NotNull MessageProvider<T> line
) implements CloudCommand<CommandSourceStack> {

    @Override
    public @NotNull Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder) {
        return builder.literal(this.name)
                .permission(this.permission)
                .flag(this.target.flag())
                .handler(context -> this.target.resolve(context).ifPresent(player -> show(context, player)));
    }

    private void show(@NotNull CommandContext<CommandSourceStack> context, @NotNull OnlinePlayer player) {
        CommandSender sender = context.sender().getSender();
        Collection<T> found = this.elements.apply(player);
        Component body = found.isEmpty()
                ? this.messageContainer.messageFor(this.noneKey)
                : CommandUtil.buildListMessage(this.messageContainer, this.line, found);
        sender.sendMessage(CommandUtil.playerTargetSectionHeader(this.messageContainer, sender, player.getPlayer(),
                this.headerKey).appendNewline().append(body));
    }
}
