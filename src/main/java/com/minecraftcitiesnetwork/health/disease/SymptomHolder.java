package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;

public interface SymptomHolder {

    void applySymptoms(@Nonnull OnlinePlayer onlinePlayer, @Nonnull Collection<Symptom> symptoms);

    void removeSymptom(@Nonnull OnlinePlayer onlinePlayer, @Nonnull Symptom symptom);

    @Nonnull
    List<Symptom> activeSymptoms(@Nonnull OnlinePlayer onlinePlayer);

    /**
     * @param source why the effects are being applied; {@link EffectSource#NEW} also messages the player
     */
    void applyEffects(@Nonnull OnlinePlayer onlinePlayer, @Nonnull EffectSource source);

    void removeEffects(@Nonnull OnlinePlayer onlinePlayer);

}
