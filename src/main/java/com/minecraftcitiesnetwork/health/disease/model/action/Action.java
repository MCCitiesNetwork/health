package com.minecraftcitiesnetwork.health.disease.model.action;

import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public abstract class Action {
    private final int interval;

    protected Action(int interval) {
        this.interval = interval;
    }

    public int getInterval() {
        return this.interval;
    }

    public abstract void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder);

    /** Undoes whatever outlasts {@link #apply}. Most actions leave nothing behind. */
    public void remove(OnlinePlayer onlinePlayer) {
    }

    /** Puts back what dying removed. Most actions lose nothing by it, and what they already did is not repeated. */
    public void restoreAfterDeath(@NotNull OnlinePlayer onlinePlayer) {
    }
}

