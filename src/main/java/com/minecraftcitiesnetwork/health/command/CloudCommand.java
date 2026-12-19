package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.incendo.cloud.Command;
import org.jetbrains.annotations.NotNull;


public interface CloudCommand {

    @NotNull
    Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder);

}
