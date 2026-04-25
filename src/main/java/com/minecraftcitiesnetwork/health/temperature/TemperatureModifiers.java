package com.minecraftcitiesnetwork.health.temperature;

import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.temperature.impl.ArmorModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.BiomeModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.CampfireModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.LavaModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.NetherModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.NightModifier;
import com.minecraftcitiesnetwork.health.temperature.impl.RainModifier;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;

public final class TemperatureModifiers {

    private final List<TempModifier> modifiers;

    public TemperatureModifiers(@Nonnull Plugin plugin, @Nonnull PluginConfiguration configuration) {
        this.modifiers = List.of(
                new BiomeModifier(plugin, configuration),
                new CampfireModifier(configuration),
                new LavaModifier(configuration),
                new NightModifier(configuration),
                new RainModifier(configuration),
                new ArmorModifier(configuration),
                new NetherModifier(configuration)
        );
    }

    @Nonnull
    public List<TempModifier> modifiers() {
        return Collections.unmodifiableList(this.modifiers);
    }
}
