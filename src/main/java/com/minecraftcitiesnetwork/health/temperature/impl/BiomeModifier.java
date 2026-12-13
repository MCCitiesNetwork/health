package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.utils.Keys;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.BiomeStay;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

public class BiomeModifier implements TempModifier {

    private record BiomeEntry(@NotNull Biome biome, long time) {
    }

    private static final TypedKey<BiomeEntry> KEY_BIOME_DATA = new TypedKey<>(Keys.create("biome-data"));

    private final Map<Biome, Double> offsets;
    private final Map<Biome, BiomeStay> stays;

    public BiomeModifier(@NotNull Temperature settings, @NotNull Logger logger) {
        this.offsets = byBiome(settings.biomeOffset(), "biome-offset", logger);
        this.stays = byBiome(settings.biomeStay(), "biome-stay", logger);
        this.stays.values().removeIf(stay -> stay.intervalSeconds() <= 0);
    }

    private static <T> Map<Biome, T> byBiome(@NotNull Map<String, T> settings, @NotNull String setting,
                                             @NotNull Logger logger) {
        Map<Biome, T> byBiome = new HashMap<>();
        settings.forEach((name, value) -> {
            Biome biome = resolveConfiguredBiome(name);
            if (biome == null) {
                logger.warning("Unknown biome in temperature." + setting + ": " + name);
            } else {
                byBiome.put(biome, value);
            }
        });
        return byBiome;
    }

    @Override
    public double getValue(@NotNull OnlinePlayer player) {
        BiomeEntry current = markCurrentBiome(player);
        double temp = this.offsets.getOrDefault(current.biome(), 0.0);
        BiomeStay stay = this.stays.get(current.biome());
        if (stay != null) {
            long secondsSinceEntered = (System.currentTimeMillis() - current.time()) / 1000L;
            temp += secondsSinceEntered / stay.intervalSeconds() * stay.temperature();
        }
        return temp;
    }

    @NotNull
    private static BiomeEntry markCurrentBiome(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        Biome currentBiome = player.getLocation().getBlock().getBiome();
        Optional<BiomeEntry> optional = onlinePlayer.keyValueStore().value(KEY_BIOME_DATA);
        if (optional.isPresent() && optional.get().biome().equals(currentBiome)) {
            return optional.get();
        }
        BiomeEntry biomeData = new BiomeEntry(currentBiome, System.currentTimeMillis());
        onlinePlayer.keyValueStore().value(KEY_BIOME_DATA, biomeData);
        return biomeData;
    }

    /**
     * Bare keys use the {@code minecraft} namespace (e.g. {@code DESERT} → {@code minecraft:desert}).
     * Use {@code namespace:id} for custom biomes.
     */
    @Nullable
    private static Biome resolveConfiguredBiome(@NotNull String rawKey) {
        NamespacedKey key = NamespacedKey.fromString(rawKey.trim().toLowerCase(Locale.ROOT));
        return key == null ? null : RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(key);
    }
}
