/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import java.util.Iterator;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.utils.Utils;

public class LavaModifier
extends TempModifier {
    private double holdLava = Configuration.CONFIGURATION.getDouble("lava-modifier.hold-lava");
    private double nearLava = Configuration.CONFIGURATION.getDouble("lava-modifier.near-lava");

    public LavaModifier() {
        super("lava");
    }

    @Override
    public double getValue(Player player) {
        int temp = 0;
        if (player.getInventory().getItemInMainHand().getType() == Material.LAVA_BUCKET || player.getInventory().getItemInOffHand().getType() == Material.LAVA_BUCKET) {
            temp = (int)((double)temp + this.holdLava);
        }
        Iterator<Block> blockIterator = Utils.getNearbyBlocks(player.getLocation(), 5);
        boolean isnearlava = false;
        while (blockIterator.hasNext()) {
            Block block = blockIterator.next();
            if (block.getType() != Material.LAVA_CAULDRON && block.getType() != Material.LAVA) continue;
            isnearlava = true;
        }
        if (isnearlava) {
            temp = (int)((double)temp + this.nearLava);
        }
        return temp;
    }
}

