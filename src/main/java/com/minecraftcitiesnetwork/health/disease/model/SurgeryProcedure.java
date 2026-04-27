package com.minecraftcitiesnetwork.health.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record SurgeryProcedure(
        @Setting("requires-basin-proximity") boolean requiresBasinProximity,
        @Setting("max-distance-blocks") double maxDistanceBlocks,
        @Setting("max-procedure-window") @Required @Nonnull Duration maxProcedureWindow,
        @Setting("stale-basin-threshold") @Nullable Duration staleBasinThreshold,
        @Setting @Required @Nonnull List<SurgeryStep> steps,
        @Setting("interruption-rules") @Nonnull List<SurgeryInterruptionRule> interruptionRules
) {

    public SurgeryProcedure(
            boolean requiresBasinProximity,
            double maxDistanceBlocks,
            @Nonnull Duration maxProcedureWindow,
            @Nullable Duration staleBasinThreshold,
            @Nullable List<SurgeryStep> steps,
            @Nullable List<SurgeryInterruptionRule> interruptionRules
    ) {
        this.requiresBasinProximity = requiresBasinProximity;
        this.maxDistanceBlocks = maxDistanceBlocks <= 0.0D ? 4.0D : maxDistanceBlocks;
        this.maxProcedureWindow = maxProcedureWindow;
        this.staleBasinThreshold = staleBasinThreshold;
        this.steps = steps == null ? Collections.emptyList() : List.copyOf(steps);
        this.interruptionRules = interruptionRules == null
                ? Collections.emptyList()
                : List.copyOf(interruptionRules);
    }
}
