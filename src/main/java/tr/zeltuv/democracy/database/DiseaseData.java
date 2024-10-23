package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class DiseaseData {

    private final String disease;

    private final Set<String> symptoms;

    public DiseaseData(@Nonnull DiseaseData other) {
        this.disease = other.disease;
        this.symptoms = new HashSet<>(other.symptoms);
    }

    public DiseaseData(@Nonnull String disease) {
        this.disease = disease;
        this.symptoms = new HashSet<>();
    }

    public DiseaseData(@Nonnull String disease, @Nonnull Set<String> symptoms) {
        this.disease = disease;
        this.symptoms = new HashSet<>(symptoms);
    }

    @Nonnull
    public String disease() {
        return this.disease;
    }

    @Nonnull
    public Set<String> symptoms() {
        return Set.copyOf(this.symptoms);
    }

    public void addSymptom(@Nonnull String symptom) {
        this.symptoms.add(symptom);
    }

    public void addSymptoms(@Nonnull Collection<String> symptoms) {
        this.symptoms.addAll(symptoms);
    }

    public void removeSymptom(@Nonnull String symptom) {
        this.symptoms.remove(symptom);
    }

    public void removeSymptoms(@Nonnull Collection<String> symptoms) {
        this.symptoms.removeAll(symptoms);
    }

    public void clearSymptoms() {
        this.symptoms.clear();
    }

}
