/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.disease.action;

import org.bukkit.entity.Player;
import tr.zeltuv.democracy.disease.action.ActionType;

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

    public abstract void apply(Player var1);

    public abstract void remove(Player var1);
}

