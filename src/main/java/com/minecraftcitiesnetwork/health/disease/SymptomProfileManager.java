package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SymptomProfileManager {

    private final TypedKey<KeyValueStore> profileStoreKey;

    public SymptomProfileManager(@NotNull Key key) {
        this.profileStoreKey = new TypedKey<>(KeyValueStore.class, key);
    }

    public TypedKey<SymptomProfile> createKey(@NotNull Identifiable identifiable) {
        return new TypedKey<>(SymptomProfile.class, Key.key(identifiable.id()));
    }

    public void applySymptoms(@NotNull OnlinePlayer onlinePlayer,
                              @NotNull TypedKey<SymptomProfile> symptomProfileKey,
                              @NotNull Collection<Symptom> symptoms) {
        KeyValueStore valueStore = onlinePlayer.keyValueStore()
                .getOrCreate(this.profileStoreKey, KeyValueStore::new);
        SymptomProfile symptomProfile = new SymptomProfile(symptoms);
        valueStore.value(symptomProfileKey, symptomProfile);
    }

    public void removeSymptoms(@NotNull OnlinePlayer onlinePlayer,
                               @NotNull TypedKey<SymptomProfile> symptomProfileKey) {
        onlinePlayer.keyValueStore().value(profileStoreKey).ifPresent(store -> store.remove(symptomProfileKey));
    }

    public void removeSymptom(@NotNull OnlinePlayer onlinePlayer,
                              @NotNull TypedKey<SymptomProfile> symptomProfileKey,
                              @NotNull Symptom symptom) {
        onlinePlayer.keyValueStore().value(profileStoreKey).ifPresent(kvStore -> {
            Optional<SymptomProfile> symptomProfile = kvStore.value(symptomProfileKey)
                    .flatMap(profile -> profile.withoutSymptom(symptom));
            if (symptomProfile.isEmpty()) {
                kvStore.remove(symptomProfileKey);
            } else {
                kvStore.value(symptomProfileKey, symptomProfile.get());
            }
        });
    }

    public List<Symptom> getSymptoms(
            @NotNull OnlinePlayer onlinePlayer,
            @NotNull TypedKey<SymptomProfile> symptomProfileKey
    ) {
        return onlinePlayer.keyValueStore().value(profileStoreKey)
                .flatMap(kvStore -> kvStore.value(symptomProfileKey))
                .map(SymptomProfile::symptoms)
                .orElse(Collections.emptyList());
    }

}
