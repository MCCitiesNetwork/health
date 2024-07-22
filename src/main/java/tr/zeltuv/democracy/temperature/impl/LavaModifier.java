/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;

public class LavaModifier extends TempModifier {

    private final double holdLava = Configuration.CONFIGURATION.getDouble("lava-modifier.hold-lava");
    private final double nearLava = Configuration.CONFIGURATION.getDouble("lava-modifier.near-lava");

    public LavaModifier() {
        super("lava");
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        int temp = 0;
        if (player.getInventory().getItemInMainHand().getType() == Material.LAVA_BUCKET || player.getInventory().getItemInOffHand().getType() == Material.LAVA_BUCKET) {
            temp = (int)(temp + this.holdLava);
        }
        boolean isNearLava = Utils.findBlockNearby(LavaModifier::isLava, player.getLocation(), 5);
        if (isNearLava) {
          return (int)(temp + this.nearLava);
        }
        return temp;
    }

    private static boolean isLava(@Nonnull Block block) {
        return block.getType() == Material.LAVA_CAULDRON || block.getType() == Material.LAVA;
    }
}

