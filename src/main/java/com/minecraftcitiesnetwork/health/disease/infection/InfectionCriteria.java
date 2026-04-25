package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import javax.annotation.Nonnull;

public interface InfectionCriteria {

    boolean canInfect(@Nonnull OnlinePlayer subject);

    @Nonnull
    Component buildInfectionMessage(@Nonnull MessageContainer messageContainer);

}
