package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.SymptomData;

import javax.annotation.Nonnull;

public record DiseaseSymptomData(@Nonnull Symptom symptom, @Nonnull SymptomData symptomData) {
}
