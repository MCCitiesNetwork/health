package com.minecraftcitiesnetwork.health.temperature.impl;

import org.bukkit.World;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;

public class NetherModifier extends TempModifier {

    private final double nether;

    public NetherModifier(PluginConfiguration configuration) {
        super("nether");
        this.nether = configuration.root().temperature().nether();
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        if (player.getWorld().getEnvironment() == World.Environment.NETHER) {
            return this.nether;
        }
        return 0.0;
    }
}

