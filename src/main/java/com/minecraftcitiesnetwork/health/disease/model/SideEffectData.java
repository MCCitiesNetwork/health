package com.minecraftcitiesnetwork.health.disease.model;

import com.minecraftcitiesnetwork.health.utils.Utils;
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

    /** An unavoidable side effect needs no chance, and ignores one that is given. */
    public SideEffectData {
        if (cause == SideEffectCause.UNAVOIDABLE) {
            chancePercent = 100.0D;
        } else if (chancePercent == null) {
            throw new IllegalArgumentException("chance-percent is required when the cause is MISDIAGNOSIS");
        } else {
            Utils.requirePercent(chancePercent, "chance-percent");
        }
    }
}
