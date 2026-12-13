package com.minecraftcitiesnetwork.health.temperature.impl;

import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.configuration.BiomeStay;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.Temperature;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.BiomeData;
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

public class BiomeModifier extends TempModifier {

    public static final TypedKey<UserBiomeData> KEY_BIOME_DATA = new TypedKey<>(UserBiomeData.class,
            Key.key("health:biome_data"));

    private final Map<Biome, Double> tempPerBiome = new HashMap<>();
    private final Map<Biome, BiomeData> biomeDatas = new HashMap<>();

    public BiomeModifier(@NotNull Plugin plugin, PluginConfiguration configuration) {
        super("biome");
        Temperature temperature = configuration.root().temperature();
        for (Map.Entry<String, Double> entry : temperature.biomeOffset().entrySet()) {
            String key = entry.getKey();
            Biome biome = resolveConfiguredBiome(key);
            if (biome == null) {
                plugin.getLogger().warning("Unknown biome in temperature.biome-offset: " + key);
                continue;
            }
            this.tempPerBiome.put(biome, entry.getValue());
        }
        for (Map.Entry<String, BiomeStay> entry : temperature.biomeStay().entrySet()) {
            String key = entry.getKey();
            BiomeStay stay = entry.getValue();
            int intervalSeconds = stay.intervalSeconds();
            if (intervalSeconds <= 0) {
                continue;
            }
            Biome biome = resolveConfiguredBiome(key);
            if (biome == null) {
                plugin.getLogger().warning("Unknown biome in temperature.biome-stay: " + key);
                continue;
            }
            this.biomeDatas.put(biome, new BiomeData(intervalSeconds, stay.temperature()));
        }
    }

    @Override
    public double getValue(OnlinePlayer player) {
        Biome biome = player.getPlayer().getLocation().getBlock().getBiome();
        double temp = this.tempPerBiome.getOrDefault(biome, 0.0);
        UserBiomeData userBiomeData = markCurrentBiome(player);
        if (this.biomeDatas.containsKey(biome)) {
            int secondsSinceEntered = (int) ((System.currentTimeMillis() - userBiomeData.time()) / 1000L);
            int i = secondsSinceEntered / this.biomeDatas.get(biome).getTime();
            temp += i * this.biomeDatas.get(biome).getTemperature();
        }
        return temp;
    }

    @NotNull
    public UserBiomeData markCurrentBiome(@NotNull OnlinePlayer onlinePlayer) {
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
