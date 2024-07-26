/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Biome
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.BiomeData;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.temperature.UserBiomeData;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class BiomeModifier extends TempModifier {

    public static final TypedKey<UserBiomeData> KEY_BIOME_DATA = new TypedKey<>(UserBiomeData.class,
            Key.key("democracyhealth:biome_data"));

    private final Map<Biome, Double> tempPerBiome = new HashMap<>();
    private final Map<Biome, BiomeData> biomeDatas = new HashMap<>();

    public BiomeModifier() {
        super("biome");
        double temp;
        for (String key : Configuration.CONFIGURATION.getFileConfiguration().getConfigurationSection("biome-modifier").getKeys(false)) {
            temp = Configuration.CONFIGURATION.getDouble("biome-modifier." + key);
            Biome biome = Biome.valueOf(key.toUpperCase());
            this.tempPerBiome.put(biome, temp);
        }
        ConfigurationSection markedTimeSection = Configuration.CONFIGURATION.getFileConfiguration()
                .getConfigurationSection("markedTime-biome-modifier");
        if (markedTimeSection != null) {
            for (String key : markedTimeSection.getKeys(false)) {
                temp = Configuration.CONFIGURATION.getDouble("markedTime-biome-modifier." + key + ".temperature");
                int time = Configuration.CONFIGURATION.getInt("markedTime-biome-modifier." + key + ".markedTime");
                Biome biome = Biome.valueOf(key.toUpperCase());
                this.biomeDatas.put(biome, new BiomeData(time, temp));
            }
        }
    }

    @Override
    public double getValue(OnlinePlayer player) {
        Biome biome = player.getPlayer().getLocation().getBlock().getBiome();
        double temp = this.tempPerBiome.getOrDefault(biome, 0.0);
        UserBiomeData userBiomeData = markCurrentBiome(player);
        if (this.biomeDatas.containsKey(biome)) {
            int second = (int) ((System.currentTimeMillis() - userBiomeData.time() / 1000L));
            int i = second / this.biomeDatas.get(biome).getTime();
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

    public void resetBiomeData(@Nonnull OnlinePlayer onlinePlayer) {
        onlinePlayer.keyValueStore().remove(KEY_BIOME_DATA);
    }

}

