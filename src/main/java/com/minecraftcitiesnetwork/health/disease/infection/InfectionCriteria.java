package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public interface InfectionCriteria {

    boolean canInfect(@NotNull OnlinePlayer subject);

    @NotNull
    Component buildInfectionMessage(@NotNull MessageContainer messageContainer);

}
