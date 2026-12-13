package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class SymptomProfile {

    private final List<Symptom> symptoms;
    private final List<Action> actions;
    private final List<SoundData> sounds;

    public SymptomProfile(@NotNull Collection<Symptom> symptoms) {
        this.symptoms = List.copyOf(symptoms);
        this.actions = flattenActions(symptoms);
        this.sounds = flattenSounds(symptoms);
    }

    @NotNull
    public Optional<SymptomProfile> withoutSymptom(@NotNull Symptom symptom) {
        Collection<Symptom> newSymptoms = new ArrayList<>(this.symptoms);
        newSymptoms.remove(symptom);
        if (newSymptoms.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SymptomProfile(newSymptoms));
    }

    @NotNull
    private static List<Action> flattenActions(@NotNull Collection<Symptom> symptoms) {
        List<Action> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().actions());
        }
        return list;
    }

    @NotNull
    private static List<SoundData> flattenSounds(@NotNull Collection<Symptom> symptoms) {
        List<SoundData> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().sounds());
        }
        return list;
    }

    @NotNull
    public List<Symptom> symptoms() {
        return this.symptoms;
    }

    @NotNull
    public List<Action> actions() {
        return this.actions;
    }

    @NotNull
    public List<SoundData> sounds() {
        return this.sounds;
    }
}
