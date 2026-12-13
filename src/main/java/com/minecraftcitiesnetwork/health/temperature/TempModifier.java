package com.minecraftcitiesnetwork.health.temperature;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

/** Something that makes a player warmer or colder than the default temperature. */
@FunctionalInterface
public interface TempModifier {

    /** @return how many degrees to add for this player right now */
    double getValue(@NotNull OnlinePlayer onlinePlayer);
}
