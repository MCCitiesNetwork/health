package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Something that gives a player symptoms. The player's records say which ones they have from it. */
public interface SymptomHolder extends Identifiable {

    @NotNull
    List<Symptom> activeSymptoms(@NotNull OnlinePlayer onlinePlayer);

    /** Puts the symptoms in the player's records into effect again. */
    default void restoreEffects(@NotNull OnlinePlayer onlinePlayer) {
        activeSymptoms(onlinePlayer)
                .forEach(symptom -> symptom.applyEffects(onlinePlayer, this, EffectSource.RESTORED));
    }

    /** Stops the effects and leaves the records alone. */
    default void removeEffects(@NotNull OnlinePlayer onlinePlayer) {
        activeSymptoms(onlinePlayer).forEach(symptom -> symptom.removeEffects(onlinePlayer, this));
    }
}
