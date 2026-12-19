package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import org.jetbrains.annotations.NotNull;


public record DiseaseSymptomData(@NotNull Symptom symptom, @NotNull SymptomData symptomData) {
}
