package com.minecraftcitiesnetwork.health.disease.model;

import java.time.Duration;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record SideEffectData(
        @Setting @Required @NotNull String symptomId,
        @Setting @Required @NotNull Duration duration,
        @Setting @NotNull Double chancePercent,
        @Setting @Required @NotNull SideEffectCause cause
) {

    /** An unavoidable side effect needs no chance. */
    public SideEffectData {
        if (chancePercent == null) {
            if (cause == SideEffectCause.MISDIAGNOSIS) {
                throw new IllegalArgumentException("chance-percent is required when the cause is MISDIAGNOSIS");
            }
            chancePercent = 0.0D;
        }
    }
}
