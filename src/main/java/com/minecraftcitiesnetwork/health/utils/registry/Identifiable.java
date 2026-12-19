package com.minecraftcitiesnetwork.health.utils.registry;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;


public interface Identifiable {

    @NotNull
    String id();

    @NotNull
    Component name();
}
