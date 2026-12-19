package com.minecraftcitiesnetwork.health.disease;

import org.jetbrains.annotations.NotNull;

/** A symptom a player has from one disease or treatment. */
public record SymptomCause(@NotNull SymptomHolder holder, @NotNull Symptom symptom) {
}
