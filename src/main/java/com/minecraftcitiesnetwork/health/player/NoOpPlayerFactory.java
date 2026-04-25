package com.minecraftcitiesnetwork.health.player;

import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.PlayerData;

public class NoOpPlayerFactory implements PlayerFactory {

    @NotNull
    @Override
    public OnlinePlayer createOnlinePlayer(@NotNull PlayerData playerData) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
