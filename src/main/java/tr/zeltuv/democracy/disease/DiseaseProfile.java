package tr.zeltuv.democracy.disease;

import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.utils.model.SoundData;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class DiseaseProfile {

    private final List<Symptom> symptoms;
    private final List<Action> actions;
    private final List<SoundData> sounds;

    public DiseaseProfile(@Nonnull Collection<Symptom> symptoms) {
        this.symptoms = List.copyOf(symptoms);
        this.actions = flattenActions(symptoms);
        this.sounds = flattenSounds(symptoms);
    }

    @Nonnull
    private static List<Action> flattenActions(@Nonnull Collection<Symptom> symptoms) {
        List<Action> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().actions());
        }
        return list;
    }

    @Nonnull
    private static List<SoundData> flattenSounds(@Nonnull Collection<Symptom> symptoms) {
        List<SoundData> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().sounds());
        }
        return list;
    }

    @Nonnull
    public List<Symptom> symptoms() {
        return this.symptoms;
    }

    @Nonnull
    public List<Action> actions() {
        return this.actions;
    }

    @Nonnull
    public List<SoundData> sounds() {
        return this.sounds;
    }
}
