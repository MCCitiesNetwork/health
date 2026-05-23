package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.action.CommandAction;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Set;

public interface Treatment extends Identifiable, SymptomHolder {

    @Nonnull
    Collection<SideEffectData> sideEffects();

    Set<Disease> curedDiseases();

    @Nonnull
    Component displayName();

    @Nonnull Collection<String> curedCommands();

    default boolean sideEffectDamageFromApplicator() {
        return false;
    }

}
