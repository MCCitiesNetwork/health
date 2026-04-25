package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;

import javax.annotation.Nonnull;

public class HelpCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private final MessageContainer messageContainer;

    public HelpCommand(@Nonnull MessageContainer messageContainer) {
        this.messageContainer = messageContainer;
    }


    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("help").handler(this::handle);
    }

    public void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        sender.sendMessage(this.messageContainer.messageFor("help-message"));
    }
}
