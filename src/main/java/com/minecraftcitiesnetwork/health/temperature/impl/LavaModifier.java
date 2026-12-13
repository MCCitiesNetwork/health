package com.minecraftcitiesnetwork.health.temperature.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.Utils;
import org.jetbrains.annotations.NotNull;


public class LavaModifier extends TempModifier {

    private final double holdLava;
    private final double nearLava;

    public LavaModifier(PluginConfiguration configuration) {
        super("lava");
        this.holdLava = configuration.root().temperature().environment().lava().hold();
        this.nearLava = configuration.root().temperature().environment().lava().near();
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

    private static boolean isLava(@NotNull Block block, Material type) {
        return type == Material.LAVA_CAULDRON || type == Material.LAVA;
    }
}

