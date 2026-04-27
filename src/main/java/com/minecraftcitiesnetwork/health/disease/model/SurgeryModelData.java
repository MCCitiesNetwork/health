package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record SurgeryModelData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull Component name,
        @Setting("curable-diseases") @Nonnull List<String> curableDiseases,
        @Setting("side-effects") @Nonnull List<SideEffectData> sideEffects,
        @Setting("cured-commands") @Nonnull List<String> curedCommands,
        @Setting("self-administerable") @Nullable Boolean selfAdministerableRaw,
        @Setting @Required @Nonnull SurgeryProcedure surgery
) {

    public SurgeryModelData(
            @Nonnull String id,
            @Nonnull Component name,
            @Nullable List<String> curableDiseases,
            @Nullable List<SideEffectData> sideEffects,
            @Nullable List<String> curedCommands,
            @Nullable Boolean selfAdministerableRaw,
            @Nonnull SurgeryProcedure surgery
    ) {
        this.id = id;
        this.name = name;
        this.curableDiseases = curableDiseases == null ? Collections.emptyList() : List.copyOf(curableDiseases);
        this.sideEffects = sideEffects == null ? Collections.emptyList() : List.copyOf(sideEffects);
        this.curedCommands = curedCommands == null ? Collections.emptyList() : List.copyOf(curedCommands);
        this.selfAdministerableRaw = selfAdministerableRaw;
        this.surgery = surgery;
    }
}
