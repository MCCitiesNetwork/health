package tr.zeltuv.democracy.disease;

import tr.zeltuv.democracy.disease.model.SymptomData;

import javax.annotation.Nonnull;

public record DiseaseSymptomData(@Nonnull Symptom symptom, @Nonnull SymptomData symptomData) {
}
