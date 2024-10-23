package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final Map<String, DiseaseData> diseases;
    private final Map<String, VaccineRecord> vaccines;

    public PlayerData(@Nonnull UUID uuid) {
        this(uuid, Collections.emptySet(), Collections.emptySet());
    }

    public PlayerData(@Nonnull UUID uuid,
                      @Nonnull Collection<DiseaseData> diseases,
                      @Nonnull Collection<VaccineRecord> vaccines) {
        this.uuid = uuid;
        this.diseases = HashMap.newHashMap(diseases.hashCode());
        this.vaccines = HashMap.newHashMap(vaccines.size());
        for (VaccineRecord vaccineRecord : vaccines) {
            this.vaccines.put(vaccineRecord.vaccineId(), vaccineRecord);
        }
        for (DiseaseData diseaseData : diseases) {
            this.diseases.put(diseaseData.disease(), new DiseaseData(diseaseData));
        }
    }

    public PlayerData(@Nonnull PlayerData other) {
        this.uuid = other.uuid();
        this.diseases = new HashMap<>(other.diseases);
        for (Map.Entry<String, DiseaseData> entry : this.diseases.entrySet()) {
            entry.setValue(new DiseaseData(entry.getValue()));
        }
        this.vaccines = new HashMap<>(other.vaccines);
    }

    @Nonnull
    public UUID uuid() {
        return this.uuid;
    }

    @Nonnull
    public Collection<DiseaseData> diseases() {
        return List.copyOf(this.diseases.values());
    }

    @Nonnull
    public Map<String, DiseaseData> diseaseData() {
        return Map.copyOf(this.diseases);
    }

    @Nonnull
    public Map<String, VaccineRecord> vaccines() {
        return Map.copyOf(this.vaccines);
    }

    public void addDisease(@Nonnull String disease) {
        this.diseases.computeIfAbsent(disease, DiseaseData::new);
    }

    public void addSymptoms(@Nonnull String disease, @Nonnull Collection<String> symptoms) {
        this.diseases.computeIfAbsent(disease, DiseaseData::new).addSymptoms(symptoms);
    }

    public void removeDisease(@Nonnull String disease) {
        this.diseases.remove(disease);
    }

    public void removeSymptom(@Nonnull String disease, @Nonnull String symptom) {
        DiseaseData diseaseData = this.diseases.get(disease);
        if (diseaseData != null) {
            diseaseData.removeSymptom(symptom);
        }
    }

    public void clearSymptoms(@Nonnull String disease) {
        DiseaseData diseaseData = this.diseases.get(disease);
        if (diseaseData != null) {
            diseaseData.clearSymptoms();
        }
    }

    public void clearDiseases() {
        this.diseases.clear();
    }

    public void addVaccine(@Nonnull VaccineRecord vaccine) {
        this.vaccines.put(vaccine.vaccineId(), vaccine);
    }

    public void removeVaccine(@Nonnull String vaccine) {
        this.vaccines.remove(vaccine);
    }

    public void clearVaccines() {
        this.vaccines.clear();
    }


}

