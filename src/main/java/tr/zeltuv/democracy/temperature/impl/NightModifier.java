/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

public class NightModifier extends TempModifier {

    private final double outHouse = Configuration.CONFIGURATION.getDouble("night-modifier.out-house");

    public NightModifier() {
        super("night");
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        long time = player.getWorld().getTime();
        if (time > 13000L && time < 23000L) {
            Block highestBlock = player.getLocation().getWorld().getHighestBlockAt(player.getLocation());
            if (highestBlock.getY() > player.getEyeLocation().getBlockY() && highestBlock.getY() < player.getEyeLocation().getBlockY() + 20) {
                return 0.0;
            }
            return this.outHouse;
        }
        return 0.0;
    }
}

