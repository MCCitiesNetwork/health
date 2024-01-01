/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.temperature;

public class BiomeData {
    private int time;
    private double temperature;

    public BiomeData(int time, double temperature) {
        this.time = time;
        this.temperature = temperature;
    }

    public int getTime() {
        return this.time;
    }

    public double getTemperature() {
        return this.temperature;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
}

