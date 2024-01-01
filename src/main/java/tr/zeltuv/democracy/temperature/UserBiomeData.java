/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Biome
 */
package tr.zeltuv.democracy.temperature;

import org.bukkit.block.Biome;

public class UserBiomeData {
    private Biome biome;
    private long time;

    public UserBiomeData(Biome biome, long time) {
        this.biome = biome;
        this.time = time;
    }

    public Biome getBiome() {
        return this.biome;
    }

    public long getTime() {
        return this.time;
    }

    public void setBiome(Biome biome) {
        this.biome = biome;
    }

    public void setTime(long time) {
        this.time = time;
    }
}

