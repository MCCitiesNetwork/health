package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;


public class ListGameModelCommand<C extends CommandSourceStack, T extends Identifiable> implements CloudCommand<C> {

    private final MessageContainer messageContainer;
    private final GameModelRegistry<T> registry;
    private final CommandUtil.MessageProvider<T> listEntryProvider;
    private final String name;
    private final String permission;
    private final String headerKey;

    public ListGameModelCommand(
            @NotNull String name,
            @NotNull String permission,
            @NotNull GameModelRegistry<T> registry,
            @NotNull MessageContainer messageContainer,
            @NotNull String headerMessageKey,
            @NotNull CommandUtil.MessageProvider<T> listEntryProvider
    ) {
        this.name = name;
        this.permission = permission;
        this.headerKey = headerMessageKey;
        this.registry = registry;
        this.messageContainer = messageContainer;
        this.listEntryProvider = listEntryProvider;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal(this.name)
                .permission(this.permission)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component headerMessage = CommandUtil.sectionWithPrefix(this.messageContainer, this.headerKey);
        Component listMessage = CommandUtil.buildListMessage(this.messageContainer,
                this.listEntryProvider,
                this.registry.values());
        Component hint = this.messageContainer.messageFor("messages.list-hint");
        sender.sendMessage(headerMessage.appendNewline().append(listMessage).appendNewline().append(hint));
    }

}
