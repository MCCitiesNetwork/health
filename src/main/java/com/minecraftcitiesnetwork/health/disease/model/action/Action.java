/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.minecraftcitiesnetwork.health.disease.model.action;

import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public abstract class Action {
    private final ActionType actionType;
    private final int interval;

    protected Action(ActionType type, int interval) {
        this.actionType = type;
        this.interval = interval;
    }

    public ActionType getActionType() {
        return this.actionType;
    }

    public int getInterval() {
        return this.interval;
    }

    public abstract void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder);

    public abstract void remove(OnlinePlayer onlinePlayer);
}

