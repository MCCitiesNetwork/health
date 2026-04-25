package com.minecraftcitiesnetwork.health.temperature;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

public abstract class TempModifier {
    private String typeId;

    public TempModifier(String typeId) {
        this.typeId = typeId;
    }

    public abstract double getValue(OnlinePlayer onlinePlayer);

    public String getTypeId() {
        return this.typeId;
    }
}

