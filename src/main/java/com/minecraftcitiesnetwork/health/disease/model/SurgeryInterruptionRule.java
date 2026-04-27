package com.minecraftcitiesnetwork.health.disease.model;

import javax.annotation.Nonnull;

public interface SurgeryInterruptionRule {

    @Nonnull
    SurgeryInterruptionRuleType type();

    @Nonnull
    SurgeryInterruptionConsequence consequence();
}
