package com.minecraftcitiesnetwork.health.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.surgery.SurgerySeverity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record SurgeryInterruptionConsequence(
        @Setting @Required @Nonnull SurgerySeverity severity,
        @Setting("success-chance-multiplier") double successChanceMultiplier,
        @Setting boolean abort,
        @Setting("reset-progress") boolean resetProgress,
        @Setting("lockout-duration") @Nullable Duration lockoutDuration,
        @Setting("side-effects") @Nonnull List<SideEffectData> sideEffects
) {

    public SurgeryInterruptionConsequence(
            @Nonnull SurgerySeverity severity,
            double successChanceMultiplier,
            boolean abort,
            boolean resetProgress,
            @Nullable Duration lockoutDuration,
            @Nullable List<SideEffectData> sideEffects
    ) {
        this.severity = severity;
        this.successChanceMultiplier = successChanceMultiplier <= 0.0D ? 1.0D : successChanceMultiplier;
        this.abort = abort;
        this.resetProgress = resetProgress;
        this.lockoutDuration = lockoutDuration;
        this.sideEffects = sideEffects == null ? Collections.emptyList() : List.copyOf(sideEffects);
    }
}
