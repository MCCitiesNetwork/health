package com.minecraftcitiesnetwork.health.temperature.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.Utils;
import org.jetbrains.annotations.NotNull;


public class CampfireModifier extends TempModifier {

    private final double temp;
    private final double distance;

    public CampfireModifier(PluginConfiguration configuration) {
        super("campfire");
        this.temp = configuration.root().temperature().environment().campfire().temp();
        this.distance = configuration.root().temperature().environment().campfire().distance();
    }

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        boolean nearCampfire = Utils.findBlockNearby(CampfireModifier::isCampfire, player.getLocation(), (int) this.distance);
        return nearCampfire ? this.temp : 0.0;
    }

    private static boolean isCampfire(@NotNull Block block) {
        if (block.getType() != Material.CAMPFIRE) {
            return false;
        }
        return ((Campfire) block.getBlockData()).isLit();
    }
}

