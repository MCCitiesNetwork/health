package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

public interface SymptomHolder {

    void applySymptoms(@NotNull OnlinePlayer onlinePlayer, @NotNull Collection<Symptom> symptoms);

    void removeSymptom(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom);

    @NotNull
    List<Symptom> activeSymptoms(@NotNull OnlinePlayer onlinePlayer);

    /**
     * @param source why the effects are being applied; {@link EffectSource#NEW} also messages the player
     */
    void applyEffects(@NotNull OnlinePlayer onlinePlayer, @NotNull EffectSource source);

    void removeEffects(@NotNull OnlinePlayer onlinePlayer);

}
