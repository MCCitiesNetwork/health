package com.minecraftcitiesnetwork.health.player;

import com.minecraftcitiesnetwork.health.database.PlayerData;
import org.jetbrains.annotations.NotNull;


public interface PlayerFactory {

    @NotNull OnlinePlayer createOnlinePlayer(@NotNull PlayerData playerData);

}
