package com.minecraftcitiesnetwork.health.command;


import org.incendo.cloud.Command;
import org.jetbrains.annotations.NotNull;


public interface CloudCommand<C> {

    @NotNull
    Command.Builder<C> configure(@NotNull Command.Builder<C> builder);

}
