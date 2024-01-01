/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.World$Environment
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.World;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.temperature.TempModifier;

public class NetherModifier
extends TempModifier {
    private double nether = Configuration.CONFIGURATION.getDouble("nether-biome-modifier");

    public NetherModifier() {
        super("nether");
    }

    @Override
    public double getValue(Player player) {
        if (player.getWorld().getEnvironment() == World.Environment.NETHER) {
            return this.nether;
        }
        return 0.0;
    }
}

