/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature;

import org.bukkit.entity.Player;

public abstract class TempModifier {
    private String typeId;

    public TempModifier(String typeId) {
        this.typeId = typeId;
    }

    public abstract double getValue(Player var1);

    public String getTypeId() {
        return this.typeId;
    }
}

