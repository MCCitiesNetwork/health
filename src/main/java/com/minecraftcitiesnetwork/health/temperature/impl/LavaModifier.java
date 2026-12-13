package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.configuration.Lava;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

public class LavaModifier implements TempModifier {

    private static final int RADIUS = 5;

    private final double holdLava;
    private final double nearLava;
    private final NearbyBlockScanner lava = new NearbyBlockScanner("near-lava", LavaModifier::isLava, RADIUS);

    public LavaModifier(@NotNull Lava settings) {
        this.holdLava = settings.hold();
        this.nearLava = settings.near();
    }

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        PlayerInventory inventory = onlinePlayer.getPlayer().getInventory();
        int temp = 0;
        if (inventory.getItemInMainHand().getType() == Material.LAVA_BUCKET
                || inventory.getItemInOffHand().getType() == Material.LAVA_BUCKET) {
            temp = (int) this.holdLava;
        }
        if (this.nearLava != 0 && this.lava.isNear(onlinePlayer)) {
            temp = (int) (temp + this.nearLava);
        }
        return temp;
    }

    private static boolean isLava(@NotNull Block block) {
        Material type = block.getType();
        return type == Material.LAVA || type == Material.LAVA_CAULDRON;
    }
}
