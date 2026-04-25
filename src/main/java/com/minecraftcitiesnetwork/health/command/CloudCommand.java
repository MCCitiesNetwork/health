package com.minecraftcitiesnetwork.health.command;


import org.incendo.cloud.Command;

import javax.annotation.Nonnull;

public interface CloudCommand<C> {

    @Nonnull
    Command.Builder<C> configure(@Nonnull Command.Builder<C> builder);

}
