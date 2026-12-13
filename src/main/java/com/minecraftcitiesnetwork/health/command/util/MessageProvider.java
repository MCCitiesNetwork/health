package com.minecraftcitiesnetwork.health.command.util;

import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface MessageProvider<T> {

    @NotNull
    Component buildMessage(@NotNull MessageContainer messageContainer, @NotNull T element);
}
