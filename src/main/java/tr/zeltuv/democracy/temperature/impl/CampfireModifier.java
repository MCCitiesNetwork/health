/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.data.type.Campfire
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import java.util.Iterator;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.utils.Utils;

public class CampfireModifier
extends TempModifier {
    private double temp = Configuration.CONFIGURATION.getDouble("campfire-modifier.temp");
    private double distance = Configuration.CONFIGURATION.getDouble("campfire-modifier.distance");

    public CampfireModifier() {
        super("campfire");
    }

    @Override
    public double getValue(Player player) {
        Iterator<Block> blockIterator = Utils.getNearbyBlocks(player.getLocation(), (int)this.distance);
        boolean nearCampefire = false;
        while (blockIterator.hasNext()) {
            Campfire campfire;
            Block block = blockIterator.next();
            if (block.getType() != Material.CAMPFIRE || !(campfire = (Campfire)block.getBlockData()).isLit()) continue;
            nearCampefire = true;
            break;
        }
        return nearCampefire ? this.temp : 0.0;
    }
}

