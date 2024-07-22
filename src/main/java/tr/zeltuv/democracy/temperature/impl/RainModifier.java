/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

import javax.annotation.Nonnull;

public class RainModifier extends TempModifier {
    private final double outHouse = Configuration.CONFIGURATION.getDouble("rain-modifier.out-house");

    public RainModifier() {
        super("rain");
    }

    @Override
    public double getValue(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        World world = player.getWorld();
        if (world.hasStorm()) {
            Block highestBlock = player.getLocation().getWorld().getHighestBlockAt(player.getLocation());
            if (highestBlock.getY() > player.getEyeLocation().getBlockY() && highestBlock.getY() < player.getEyeLocation().getBlockY() + 20) {
                return 0.0;
            }
            return this.outHouse;
        }
        return 0.0;
    }
}

