package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import net.kyori.adventure.text.Component;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;

public interface Treatment extends Identifiable, SymptomHolder {

    @NotNull
    Collection<SideEffectData> sideEffects();

    Set<Disease> curedDiseases();

    @NotNull
    Component displayName();

    @NotNull Collection<String> curedCommands();

    void removeSymptom(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom);

    default boolean sideEffectDamageFromApplicator() {
        return false;
    }

}
