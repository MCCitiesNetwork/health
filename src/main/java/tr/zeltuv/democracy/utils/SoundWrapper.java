/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Sound
 */
package tr.zeltuv.democracy.utils;

import org.bukkit.Sound;

public class SoundWrapper {
    private Sound sound;
    private int yaw;
    private int pitch;

    public SoundWrapper(Sound sound, int yaw, int pitch) {
        this.sound = sound;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public SoundWrapper(String data) {
        String[] strings = data.split(":");
        this.sound = Sound.valueOf((String)strings[0].toUpperCase());
        this.yaw = Integer.parseInt(strings[1]);
        this.pitch = Integer.parseInt(strings[2]);
    }

    public String toString() {
        return this.sound + ":" + this.yaw + ":" + this.pitch;
    }

    public Sound getSound() {
        return this.sound;
    }

    public int getYaw() {
        return this.yaw;
    }

    public int getPitch() {
        return this.pitch;
    }
}

