package com.minecraftcitiesnetwork.health.disease;

/**
 * Why effects are being applied, which decides whether the symptom message is sent.
 * Effects are re-applied from stored data on join, on reload and on respawn.
 */
public enum EffectSource {

    /** Newly caught or newly administered. */
    NEW,

    /** Restored from stored data. */
    RESTORED;

    public boolean announces() {
        return this == NEW;
    }
}
