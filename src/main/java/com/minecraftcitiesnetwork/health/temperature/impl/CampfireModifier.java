package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.configuration.Campfire;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.jetbrains.annotations.NotNull;

public class CampfireModifier implements TempModifier {

    private final double temp;
    private final NearbyBlockScanner campfires;

    public CampfireModifier(@NotNull Campfire settings) {
        this.temp = settings.temp();
        this.campfires = new NearbyBlockScanner("near-campfire", CampfireModifier::isLitCampfire,
                (int) settings.distance());
    }

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        return this.temp != 0 && this.campfires.isNear(onlinePlayer) ? this.temp : 0.0;
    }

    private static boolean isLitCampfire(@NotNull Block block) {
        return block.getType() == Material.CAMPFIRE && ((Lightable) block.getBlockData()).isLit();
    }
}
