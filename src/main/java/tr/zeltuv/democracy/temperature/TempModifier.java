/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature;

import tr.zeltuv.democracy.player.OnlinePlayer;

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

