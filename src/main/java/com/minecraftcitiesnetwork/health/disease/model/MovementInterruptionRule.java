package com.minecraftcitiesnetwork.health.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;

@ConfigSerializable
public record MovementInterruptionRule(
        @Setting("distance-threshold") @Required double distanceThreshold,
        @Setting @Required @Nonnull SurgeryInterruptionConsequence consequence
) implements SurgeryInterruptionRule {

    @Nonnull
    @Override
    public SurgeryInterruptionRuleType type() {
        return SurgeryInterruptionRuleType.MOVEMENT;
    }
}
