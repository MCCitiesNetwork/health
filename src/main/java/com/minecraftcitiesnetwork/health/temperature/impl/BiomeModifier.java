package com.minecraftcitiesnetwork.health.temperature.impl;

import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.configuration.BiomeStay;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.temperature.UserBiomeData;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.logging.Logger;

public class BiomeModifier implements TempModifier {

    private static final TypedKey<UserBiomeData> KEY_BIOME_DATA = new TypedKey<>(UserBiomeData.class,
            Key.key("health:biome_data"));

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
        UserBiomeData current = markCurrentBiome(player);
        double temp = this.offsets.getOrDefault(current.biome(), 0.0);
        BiomeStay stay = this.stays.get(current.biome());
        if (stay != null) {
            long secondsSinceEntered = (System.currentTimeMillis() - current.time()) / 1000L;
            temp += secondsSinceEntered / stay.intervalSeconds() * stay.temperature();
        }
        return temp;
    }

    @NotNull
    private static UserBiomeData markCurrentBiome(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        Biome currentBiome = player.getLocation().getBlock().getBiome();
        Optional<UserBiomeData> optional = onlinePlayer.keyValueStore().value(KEY_BIOME_DATA);
        if (optional.isPresent() && optional.get().biome().equals(currentBiome)) {
            // If they are still in the same biome don't do anything
            return optional.get();
        }
        // Mark that the current biome the player is in
        UserBiomeData biomeData = new UserBiomeData(currentBiome, System.currentTimeMillis());
        onlinePlayer.keyValueStore().value(KEY_BIOME_DATA, biomeData);
        return biomeData;
    }

    /**
     * Resolves a config key to a {@link Biome} via {@link RegistryAccess#registryAccess()}
     * and {@link RegistryKey#BIOME} (replaces deprecated {@link Registry#BIOME}).
     * Bare keys use the {@code minecraft} namespace (e.g. {@code DESERT} → {@code minecraft:desert}).
     * Use {@code namespace:id} for custom biomes.
     */
    @Nullable
    private static Biome resolveConfiguredBiome(@NotNull String rawKey) {
        String trimmed = rawKey.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        NamespacedKey namespacedKey = lower.indexOf(':') >= 0
                ? NamespacedKey.fromString(lower)
                : NamespacedKey.minecraft(lower);
        if (namespacedKey == null) {
            return null;
        }
        try {
            Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
            return registry.get(namespacedKey);
        }
        catch (IllegalArgumentException | NoSuchElementException ex) {
            return null;
        }
    }

}
