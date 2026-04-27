package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record SurgeryStep(
        @Setting("nexo-id") @Required @Nonnull String nexoId,
        @Setting("window-duration") @Required @Nonnull Duration windowDuration,
        @Setting @Required @Nonnull Component instruction,
        @Setting("on-success-side-effects") @Nonnull List<SideEffectData> onSuccessSideEffects,
        @Setting("on-failure-side-effects") @Nonnull List<SideEffectData> onFailureSideEffects
) {

    public SurgeryStep(
            @Nonnull String nexoId,
            @Nonnull Duration windowDuration,
            @Nonnull Component instruction,
            @Nullable List<SideEffectData> onSuccessSideEffects,
            @Nullable List<SideEffectData> onFailureSideEffects
    ) {
        this.nexoId = nexoId;
        this.windowDuration = windowDuration;
        this.instruction = instruction;
        this.onSuccessSideEffects = onSuccessSideEffects == null
                ? Collections.emptyList()
                : List.copyOf(onSuccessSideEffects);
        this.onFailureSideEffects = onFailureSideEffects == null
                ? Collections.emptyList()
                : List.copyOf(onFailureSideEffects);
    }
}
