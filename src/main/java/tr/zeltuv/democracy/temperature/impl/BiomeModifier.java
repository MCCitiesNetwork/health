package tr.zeltuv.democracy.temperature.impl;

import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.BiomeData;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.temperature.UserBiomeData;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class BiomeModifier extends TempModifier {

    public static final TypedKey<UserBiomeData> KEY_BIOME_DATA = new TypedKey<>(UserBiomeData.class,
            Key.key("democracyhealth:biome_data"));

    private final Map<Biome, Double> tempPerBiome = new HashMap<>();
    private final Map<Biome, BiomeData> biomeDatas = new HashMap<>();

    public BiomeModifier(PluginConfiguration configuration) {
        super("biome");
        double temp;
        for (String key : configuration.getFileConfiguration().getConfigurationSection("temperature.biome-offset").getKeys(false)) {
            Biome biome = resolveConfiguredBiome(key);
            if (biome == null) {
                Bukkit.getLogger().warning("[DemocracyHealth] Unknown biome in temperature.biome-offset: " + key);
                continue;
            }
            temp = configuration.getDouble("temperature.biome-offset." + key);
            this.tempPerBiome.put(biome, temp);
        }
        ConfigurationSection timeBiomeSection = configuration.getFileConfiguration()
                .getConfigurationSection("temperature.biome-stay");
        if (timeBiomeSection != null) {
            for (String key : timeBiomeSection.getKeys(false)) {
                temp = configuration.getDouble("temperature.biome-stay." + key + ".temperature");
                int intervalSeconds = configuration.getInt("temperature.biome-stay." + key + ".interval-seconds");
                if (intervalSeconds <= 0) {
                    continue;
                }
                Biome biome = resolveConfiguredBiome(key);
                if (biome == null) {
                    Bukkit.getLogger().warning("[DemocracyHealth] Unknown biome in temperature.biome-stay: " + key);
                    continue;
                }
                this.biomeDatas.put(biome, new BiomeData(intervalSeconds, temp));
            }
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

    @Nonnull
    public UserBiomeData markCurrentBiome(@Nonnull OnlinePlayer onlinePlayer) {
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
    private static Biome resolveConfiguredBiome(@Nonnull String rawKey) {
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
