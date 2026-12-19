package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.TreatmentModelData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.TaskContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import io.papermc.paper.util.Tick;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Its symptoms are the side effects it is currently having on a player. */
public final class Treatment implements Administerable, SymptomHolder {

    private final TreatmentModelData data;
    private final Set<Disease> curedDiseases;
    private final List<TreatmentSideEffect> sideEffects;

    public Treatment(@NotNull GameModelRegistry<Disease> diseaseRegistry,
                     @NotNull GameModelRegistry<Symptom> symptomRegistry, @NotNull TreatmentModelData data) {
        this.data = data;
        this.curedDiseases = diseaseRegistry.mapIds(data.curableDiseases()).collect(Collectors.toUnmodifiableSet());
        this.sideEffects = data.sideEffects().stream()
                .flatMap(sideEffect -> symptomRegistry.getFor(sideEffect.symptomId())
                        .map(symptom -> new TreatmentSideEffect(symptom, sideEffect)).stream())
                .toList();
    }

    @NotNull
    public TreatmentModelData data() {
        return this.data;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Component name() {
        return this.data.name();
    }

    @NotNull
    @Override
    public String nexoId() {
        return this.data.nexoId();
    }

    @Override
    public boolean selfAdministerable() {
        return this.data.selfAdministerable();
    }

    @Override
    public boolean administerableToOthers() {
        return this.data.administerableToOthers();
    }

    @NotNull
    public Set<Disease> curedDiseases() {
        return this.curedDiseases;
    }

    @NotNull
    public List<TreatmentSideEffect> sideEffects() {
        return this.sideEffects;
    }

    @NotNull
    @Override
    public List<Symptom> activeSymptoms(@NotNull OnlinePlayer onlinePlayer) {
        return onlinePlayer.symptoms(onlinePlayer.getPlayerData().treatmentSymptoms(this.id()));
    }

    /** Records a side effect, starts it, and ends it again after its duration. */
    void startSideEffect(@NotNull OnlinePlayer onlinePlayer, @NotNull TreatmentSideEffect sideEffect) {
        Symptom symptom = sideEffect.symptom();
        onlinePlayer.getPlayerData().addTreatmentSymptoms(this.id(), List.of(symptom.id()));
        symptom.applyEffects(onlinePlayer, this, EffectSource.NEW);
        scheduleEnd(onlinePlayer, symptom, sideEffect.data().duration());
    }

    /** How much of a side effect had passed is not stored, so each one starts its full duration again. */
    @Override
    public void restoreEffects(@NotNull OnlinePlayer onlinePlayer) {
        SymptomHolder.super.restoreEffects(onlinePlayer);
        for (Symptom symptom : activeSymptoms(onlinePlayer)) {
            this.data.sideEffects().stream()
                    .filter(sideEffect -> sideEffect.symptomId().equals(symptom.id()))
                    .findFirst()
                    .map(SideEffectData::duration)
                    .ifPresentOrElse(duration -> scheduleEnd(onlinePlayer, symptom, duration),
                            () -> onlinePlayer.getPlugin().getLogger().warning("Symptom '" + symptom.id()
                                    + "' will not end by itself: treatment '" + this.id()
                                    + "' no longer lists it as a side effect"));
        }
    }

    private void scheduleEnd(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom, @NotNull Duration duration) {
        // Each dose adds a timer, and the side effect ends with the last of them.
        TaskContainer timers = onlinePlayer.endTimers(new SymptomCause(this, symptom));
        timers.scheduleTask(() -> {
            if (!timers.isWaiting()) {
                endSideEffect(onlinePlayer, symptom);
            }
        }, Tick.tick().fromDuration(duration));
    }

    private void endSideEffect(@NotNull OnlinePlayer onlinePlayer, @NotNull Symptom symptom) {
        onlinePlayer.getPlayerData().removeTreatmentSymptom(this.id(), symptom.id());
        onlinePlayer.cancelEndTimers(new SymptomCause(this, symptom));
        symptom.removeEffects(onlinePlayer, this);
        if (activeSymptoms(onlinePlayer).isEmpty()) {
            TreatmentDamageAttribution.clearApplicator(onlinePlayer, this.id());
        }
    }

    @Override
    public void removeEffects(@NotNull OnlinePlayer onlinePlayer) {
        // Their end timers, which would cut short the same side effect from a later dose.
        activeSymptoms(onlinePlayer)
                .forEach(symptom -> onlinePlayer.cancelEndTimers(new SymptomCause(this, symptom)));
        TreatmentDamageAttribution.clearApplicator(onlinePlayer, this.id());
        SymptomHolder.super.removeEffects(onlinePlayer);
    }
}
