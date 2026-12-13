package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class SymptomProfileManager {

    private final TypedKey<KeyValueStore> profileStoreKey;

    public SymptomProfileManager(@NotNull Key key) {
        this.profileStoreKey = new TypedKey<>(key);
    }

    public TypedKey<List<Symptom>> createKey(@NotNull Identifiable identifiable) {
        return new TypedKey<>(Key.key(identifiable.id()));
    }

    public void applySymptoms(@NotNull OnlinePlayer onlinePlayer,
                              @NotNull TypedKey<List<Symptom>> symptomProfileKey,
                              @NotNull Collection<Symptom> symptoms) {
        KeyValueStore valueStore = onlinePlayer.keyValueStore()
                .getOrCreate(this.profileStoreKey, KeyValueStore::new);
        valueStore.value(symptomProfileKey, List.copyOf(symptoms));
    }

    public void removeSymptoms(@NotNull OnlinePlayer onlinePlayer,
                               @NotNull TypedKey<List<Symptom>> symptomProfileKey) {
        onlinePlayer.keyValueStore().value(profileStoreKey).ifPresent(store -> store.remove(symptomProfileKey));
    }

    public void removeSymptom(@NotNull OnlinePlayer onlinePlayer,
                              @NotNull TypedKey<List<Symptom>> symptomProfileKey,
                              @NotNull Symptom symptom) {
        onlinePlayer.keyValueStore().value(profileStoreKey).ifPresent(kvStore -> {
            List<Symptom> remaining = new ArrayList<>(kvStore.value(symptomProfileKey).orElse(List.of()));
            remaining.remove(symptom);
            if (remaining.isEmpty()) {
                kvStore.remove(symptomProfileKey);
            } else {
                kvStore.value(symptomProfileKey, List.copyOf(remaining));
            }
        });
    }

    public List<Symptom> getSymptoms(
            @NotNull OnlinePlayer onlinePlayer,
            @NotNull TypedKey<List<Symptom>> symptomProfileKey
    ) {
        return onlinePlayer.keyValueStore().value(profileStoreKey)
                .flatMap(kvStore -> kvStore.value(symptomProfileKey))
                .orElse(Collections.emptyList());
    }

}
