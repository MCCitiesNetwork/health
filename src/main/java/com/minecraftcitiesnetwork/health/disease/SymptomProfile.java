package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class SymptomProfile {

    private final List<Symptom> symptoms;
    private final List<Action> actions;
    private final List<SoundData> sounds;

    public SymptomProfile(@Nonnull Collection<Symptom> symptoms) {
        this.symptoms = List.copyOf(symptoms);
        this.actions = flattenActions(symptoms);
        this.sounds = flattenSounds(symptoms);
    }

    @Nonnull
    public Optional<SymptomProfile> withoutSymptom(@Nonnull Symptom symptom) {
        List<Symptom> newSymptoms = symptoms.stream()
                .filter(s -> !s.id().equals(symptom.id()))
                .toList();
        if (newSymptoms.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SymptomProfile(newSymptoms));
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
