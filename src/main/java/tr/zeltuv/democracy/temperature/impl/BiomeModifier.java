/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Biome
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.temperature.BiomeData;
import tr.zeltuv.democracy.temperature.ModifierEnum;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.temperature.UserBiomeData;

public class BiomeModifier
extends TempModifier {
    private Map<Player, UserBiomeData> userBiomeDatas = new ConcurrentHashMap<Player, UserBiomeData>();
    private Map<Biome, Double> tempPerBiome = new ConcurrentHashMap<Biome, Double>();
    private Map<Biome, BiomeData> biomeDatas = new ConcurrentHashMap<Biome, BiomeData>();

    public BiomeModifier() {
        super("biome");
        double temp;
        for (String key : Configuration.CONFIGURATION.getFileConfiguration().getConfigurationSection("biome-modifier").getKeys(false)) {
            temp = Configuration.CONFIGURATION.getDouble("biome-modifier." + key);
            Biome biome = Biome.valueOf((String)key.toUpperCase());
            this.tempPerBiome.put(biome, temp);
        }
        for (String key : Configuration.CONFIGURATION.getFileConfiguration().getConfigurationSection("time-biome-modifier").getKeys(false)) {
            temp = Configuration.CONFIGURATION.getDouble("time-biome-modifier." + key + ".temperature");
            int time = Configuration.CONFIGURATION.getInt("time-biome-modifier." + key + ".time");
            Biome biome = Biome.valueOf((String)key.toUpperCase());
            this.biomeDatas.put(biome, new BiomeData(time, temp));
        }
    }

    @Override
    public double getValue(Player player) {
        Biome biome = player.getLocation().getBlock().getBiome();
        double temp = this.tempPerBiome.getOrDefault(biome, 0.0);
        UserBiomeData userBiomeData = this.checkBiome(player);
        if (this.biomeDatas.containsKey(biome)) {
            int second = (int)((System.currentTimeMillis() - userBiomeData.getTime()) / 1000L);
            int i = second / this.biomeDatas.get(biome).getTime();
            temp += (double)i * this.biomeDatas.get(biome).getTemperature();
        }
        return temp;
    }

    public UserBiomeData checkBiome(Player player) {
        UserBiomeData userBiomeData;
        Biome biome = player.getLocation().getBlock().getBiome();
        if (!this.userBiomeDatas.containsKey(player)) {
            BiomeModifier biomeModifier = (BiomeModifier)ModifierEnum.BIOME.getModifier();
            userBiomeData = new UserBiomeData(player.getLocation().getBlock().getBiome(), System.currentTimeMillis());
            biomeModifier.getUserBiomeDatas().put(player, userBiomeData);
        } else {
            userBiomeData = this.userBiomeDatas.get(player);
            if (biome != userBiomeData.getBiome()) {
                userBiomeData.setBiome(player.getLocation().getBlock().getBiome());
                userBiomeData.setTime(System.currentTimeMillis());
            }
        }
        return userBiomeData;
    }

    public Map<Player, UserBiomeData> getUserBiomeDatas() {
        return this.userBiomeDatas;
    }
}

