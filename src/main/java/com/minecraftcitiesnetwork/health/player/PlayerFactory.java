package com.minecraftcitiesnetwork.health.player;

import com.minecraftcitiesnetwork.health.database.PlayerData;

import javax.annotation.Nonnull;

public interface PlayerFactory {

    @Nonnull OnlinePlayer createOnlinePlayer(@Nonnull PlayerData playerData);

}
