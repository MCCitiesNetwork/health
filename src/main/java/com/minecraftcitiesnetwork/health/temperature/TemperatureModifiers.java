package com.minecraftcitiesnetwork.health.temperature;

import com.minecraftcitiesnetwork.health.configuration.Environment;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.temperature.impl.ArmorModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.BiomeModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.CampfireModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.LavaModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.OutdoorModifier;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.logging.Logger;

public final class TemperatureModifiers {

    private TemperatureModifiers() {
    }

    /** @throws IllegalArgumentException if a setting names something that does not exist */
    @NotNull
    public static List<TempModifier> create(@NotNull Temperature settings, @NotNull Logger logger) {
        Environment environment = settings.environment();
        return List.of(
                new BiomeModifier(settings, logger),
                new CampfireModifier(environment.campfire()),
                new LavaModifier(environment.lava()),
                new OutdoorModifier(environment.night().outHouse(), TemperatureModifiers::isNight),
                new OutdoorModifier(environment.rain().outHouse(), World::hasStorm),
                new ArmorModifier(settings.armor()),
                player -> inNether(player.getPlayer().getWorld()) ? settings.nether() : 0.0);
    }

    private static boolean inNether(@NotNull World world) {
        return world.getEnvironment() == World.Environment.NETHER;
    }

    private static boolean isNight(@NotNull World world) {
        return world.getTime() > 13000L && world.getTime() < 23000L;
    }
}
