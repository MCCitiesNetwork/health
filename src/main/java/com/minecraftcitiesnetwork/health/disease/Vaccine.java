package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Vaccine implements Identifiable {

    private static final TypedKey<KeyValueStore> KEY_PROFILE_STORE =
            new TypedKey<>(KeyValueStore.class, Key.key("health:vaccine-profiles"));

    private final TypedKey<VaccineProfile> profileKey;

    private final VaccineModelData data;
    private final Set<Disease> protectedDiseases;

    public Vaccine(@Nonnull GameModelRegistry<Disease> diseaseRegistry, @Nonnull VaccineModelData data) {
        this.data = data;
        this.profileKey = new TypedKey<>(VaccineProfile.class, Key.key(data.id()));
        this.protectedDiseases = data.protectedDiseases().stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toUnmodifiableSet());
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @Nonnull
    public Component name() {
        return this.data.name();
    }

    @Nonnull
    public VaccineModelData data() {
        return this.data;
    }

    @Nonnull
    public Set<Disease> protectedDiseases() {
        return this.protectedDiseases;
    }

    public boolean isProtected(@Nonnull Disease disease) {
        return this.protectedDiseases.contains(disease);
    }

    public boolean removeIfInvalid(@Nonnull OnlinePlayer player) {
        Optional<VaccineProfile> optional = player.keyValueStore()
                .value(KEY_PROFILE_STORE)
                .flatMap(store -> store.value(this.profileKey));
        if (optional.isEmpty()) {
            return false;
        }
        VaccineProfile profile = optional.get();
        if (Instant.now().isAfter(profile.protectionExpiry())) {
            removeFrom(player);
            return true;
        }
        return false;
    }

    public void applyTo(@Nonnull OnlinePlayer player) {
        Instant expiry = Instant.now().plus(this.data.protectionLengthDuration());
        VaccineProfile vaccineProfile = new VaccineProfile(expiry);
        KeyValueStore profileStore = player.keyValueStore().getOrCreate(KEY_PROFILE_STORE, KeyValueStore::new);
        profileStore.value(this.profileKey, vaccineProfile);
        player.getPlayerData().addVaccine(new VaccineRecord(this.id(), expiry));
    }

    public void removeFrom(@Nonnull OnlinePlayer player) {
        player.keyValueStore().value(KEY_PROFILE_STORE)
                .ifPresent(store -> store.remove(this.profileKey));
        player.getPlayerData().removeVaccine(this.id());
    }

}
