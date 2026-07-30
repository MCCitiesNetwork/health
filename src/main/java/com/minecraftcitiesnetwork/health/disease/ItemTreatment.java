package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ItemTreatment implements Treatment {

    private static final SymptomProfileManager PROFILE_MANAGER =
            new SymptomProfileManager(Key.key("health:item-treatment-profile"));

    private final ItemTreatmentModelData data;
    private final Set<Disease> curedDiseases;
    private final TypedKey<SymptomProfile> profileKey;

    public ItemTreatment(
            @Nonnull GameModelRegistry<Disease> diseaseRegistry,
            @Nonnull ItemTreatmentModelData data
    ) {
        this.data = data;
        this.curedDiseases = data.curableDiseases().stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toUnmodifiableSet());
        this.profileKey = PROFILE_MANAGER.createKey(this);
    }

    public ItemTreatmentModelData data() {
        return this.data;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Set<Disease> curedDiseases() {
        return this.curedDiseases;
    }

    @NotNull
    @Override
    public Collection<SideEffectData> sideEffects() {
        return this.data.sideEffects();
    }

    @Override
    public @NotNull Collection<String> curedCommands() {
        return this.data.curedCommands();
    }

    @NotNull
    @Override
    public Component displayName() {
        return this.data.name();
    }

    @Override
    public boolean sideEffectDamageFromApplicator() {
        return this.data.sideEffectDamageFromApplicator();
    }

    @Override
    public void applySymptoms(@NotNull OnlinePlayer onlinePlayer,
                              @NotNull Collection<Symptom> symptoms) {
        PROFILE_MANAGER.applySymptoms(onlinePlayer, this.profileKey, symptoms);
        onlinePlayer.getPlayerData()
                .addTreatmentSymptoms(this.id(), symptoms.stream().map(Symptom::id).toList());
    }

    @Override
    public void removeSymptom(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom) {
        onlinePlayer.getPlayerData().removeTreatmentSymptom(this.id(), symptom.id());
        PROFILE_MANAGER.removeSymptom(onlinePlayer, this.profileKey, symptom);
        symptom.removeEffects(onlinePlayer);
        if (activeSymptoms(onlinePlayer).isEmpty()) {
            TreatmentDamageAttribution.clearApplicator(onlinePlayer, this.id());
        }
    }

    @Override
    public @NotNull List<Symptom> activeSymptoms(@NotNull OnlinePlayer onlinePlayer) {
        return PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
    }

    @Override
    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer, @Nonnull EffectSource source) {
        List<Symptom> activeSymptoms = PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
        activeSymptoms.forEach(symptom -> symptom.applyEffects(onlinePlayer, this, source));
    }

    @Override
    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        TreatmentDamageAttribution.clearApplicator(onlinePlayer, this.id());
        onlinePlayer.getPlayerData().clearTreatmentSymptoms(this.id());
        List<Symptom> activeSymptoms = PROFILE_MANAGER.getSymptoms(onlinePlayer, this.profileKey);
        activeSymptoms.forEach(symptom -> symptom.removeEffects(onlinePlayer));
        PROFILE_MANAGER.removeSymptoms(onlinePlayer, this.profileKey);
    }
}
