package tr.zeltuv.democracy.disease;

import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.model.SymptomData;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;

public class Symptom implements Identifiable {

    private final SymptomData data;

    public Symptom(@Nonnull SymptomData symptomData) {
        this.data = symptomData;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @Nonnull
    public SymptomData data() {
        return this.data;
    }
}
