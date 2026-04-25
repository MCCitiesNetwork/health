package com.minecraftcitiesnetwork.health.temperature.impl;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;

public class NightModifier extends TempModifier {

    private final double outHouse;

    public NightModifier(PluginConfiguration configuration) {
        super("night");
        this.outHouse = configuration.root().temperature().environment().night().outHouse();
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

