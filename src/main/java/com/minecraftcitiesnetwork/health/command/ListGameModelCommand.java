package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.ModelView;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;


public class ListGameModelCommand<T extends Identifiable> implements CloudCommand {

    private final ModelView<T> view;
    private final String permission;
    private final GameModelRegistry<T> registry;
    private final MessageContainer messageContainer;

    public ListGameModelCommand(
            @NotNull ModelView<T> view,
            @NotNull String permission,
            @NotNull GameModelRegistry<T> registry,
            @NotNull MessageContainer messageContainer
    ) {
        this.view = view;
        this.permission = permission;
        this.registry = registry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<CommandSourceStack> configure(Command.Builder<CommandSourceStack> builder) {
        return builder.literal("list")
                .literal(this.view.name() + "s")
                .permission(this.permission)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<CommandSourceStack> context) {
        context.sender().getSender().sendMessage(Component.join(JoinConfiguration.newlines(),
                CommandUtil.sectionWithPrefix(this.messageContainer, this.view.listHeaderKey()),
                CommandUtil.buildListMessage(this.messageContainer, this.view::listEntry, this.registry.values()),
                this.messageContainer.messageFor("messages.list-hint")));
    }
}
