package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import org.jetbrains.annotations.NotNull;

public record TreatmentSideEffect(@NotNull Symptom symptom, @NotNull SideEffectData data) {
}
