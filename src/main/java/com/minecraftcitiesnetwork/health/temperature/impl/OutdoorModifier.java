package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/** Applies while {@code condition} holds in the player's world and they have no roof close above them. */
public record OutdoorModifier(double temperature, @NotNull Predicate<World> condition) implements TempModifier {

    private static final int ROOF_HEIGHT = 20;

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        return this.condition.test(player.getWorld()) && !isUnderRoof(player) ? this.temperature : 0.0;
    }

    private static boolean isUnderRoof(@NotNull Player player) {
        int highest = player.getWorld().getHighestBlockYAt(player.getLocation());
        int eyes = player.getEyeLocation().getBlockY();
        return highest > eyes && highest < eyes + ROOF_HEIGHT;
    }
}
