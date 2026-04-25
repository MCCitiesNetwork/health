package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SymptomProfileManager {

    private final TypedKey<KeyValueStore> profileStoreKey;

    public SymptomProfileManager(@Nonnull Key key) {
        this.profileStoreKey = new TypedKey<>(KeyValueStore.class, key);
    }

    public TypedKey<SymptomProfile> createKey(@Nonnull Identifiable identifiable) {
        return new TypedKey<>(SymptomProfile.class, Key.key(identifiable.id()));
    }

    public void applySymptoms(@Nonnull OnlinePlayer onlinePlayer,
                              @Nonnull TypedKey<SymptomProfile> symptomProfileKey,
                              @Nonnull Collection<Symptom> symptoms) {
        KeyValueStore valueStore = onlinePlayer.keyValueStore()
                .getOrCreate(this.profileStoreKey, KeyValueStore::new);
        SymptomProfile symptomProfile = new SymptomProfile(symptoms);
        valueStore.value(symptomProfileKey, symptomProfile);
    }

    public void removeSymptoms(@Nonnull OnlinePlayer onlinePlayer,
                               @Nonnull TypedKey<SymptomProfile> symptomProfileKey) {
        onlinePlayer.keyValueStore().value(profileStoreKey).ifPresent(store -> store.remove(symptomProfileKey));
    }

    public void removeSymptom(@Nonnull OnlinePlayer onlinePlayer,
                              @Nonnull TypedKey<SymptomProfile> symptomProfileKey,
                              @Nonnull Symptom symptom) {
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
            @Nonnull OnlinePlayer onlinePlayer,
            @Nonnull TypedKey<SymptomProfile> symptomProfileKey
    ) {
        return onlinePlayer.keyValueStore().value(profileStoreKey)
                .flatMap(kvStore -> kvStore.value(symptomProfileKey))
                .map(SymptomProfile::symptoms)
                .orElse(Collections.emptyList());
    }

}
