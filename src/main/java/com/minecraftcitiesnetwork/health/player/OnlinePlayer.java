package com.minecraftcitiesnetwork.health.player;

import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.disease.SymptomCause;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.TaskContainer;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OnlinePlayer {

    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;

    private final Player player;

    private final KeyValueStore keyValueStore = new KeyValueStore();
    private final KeyValueStore transientKVStore = new KeyValueStore();

    private final PlayerData playerData;

    private double temperature;

    private final Plugin plugin;
    /** The symptoms in effect, each with its repeating tasks. Two causes of one symptom run side by side. */
    private final Map<SymptomCause, TaskContainer> runningSymptoms = new HashMap<>();
    private final Map<SymptomCause, TaskContainer> endTimers = new HashMap<>();

    /**
     * Tracks the next allowed infection check time per disease id so each disease can have its
     * own configured {@code check-interval} without spawning a Bukkit task per disease.
     */
    private final Map<String, Instant> nextInfectionCheck = new HashMap<>();

    public OnlinePlayer(
            @NotNull Plugin plugin,
            @NotNull DiseaseManager diseaseManager,
            @NotNull PlayerManager playerManager,
            @NotNull Player player,
            @NotNull PlayerData playerData) {
        this.plugin = plugin;
        this.diseaseManager = diseaseManager;
        this.playerManager = playerManager;
        this.player = player;
        this.playerData = playerData;
        this.temperature = playerManager.getDefaultTemp();
    }

    public void reload() {
        stopEffects();
        this.keyValueStore.clear();
        this.transientKVStore.clear();
        this.nextInfectionCheck.clear();
        getDiseases().forEach(disease -> disease.restoreEffects(this));
        activeTreatments().forEach(treatment -> treatment.restoreEffects(this));
    }

    @NotNull
    public KeyValueStore keyValueStore() {
        return this.keyValueStore;
    }

    public KeyValueStore transientKVStore() {
        return this.transientKVStore;
    }

    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }

    public PlayerData getPlayerData() {
        return this.playerData;
    }

    public void tickStart() {
        updateTemperature();
        checkVaccinationStatus();
    }

    public void tickMiddle() {
        transmitDiseasesToNearbyPlayers();
    }

    public void tickEnd() {
        checkAndApplyDiseases();
        this.transientKVStore.clear();
    }

    /** Marks a symptom as in effect, in place of an earlier run from the same cause. */
    @NotNull
    public TaskContainer startSymptom(@NotNull SymptomCause cause) {
        shutdownTasks(this.runningSymptoms.remove(cause));
        return this.runningSymptoms.computeIfAbsent(cause, unused -> new TaskContainer(this.plugin));
    }

    /** @return whether the player is now without the symptom, which another cause can keep in effect */
    public boolean endSymptom(@NotNull SymptomCause cause) {
        TaskContainer tasks = this.runningSymptoms.remove(cause);
        shutdownTasks(tasks);
        return tasks != null
                && this.runningSymptoms.keySet().stream().noneMatch(other -> other.symptom() == cause.symptom());
    }

    @NotNull
    public TaskContainer endTimers(@NotNull SymptomCause cause) {
        return this.endTimers.computeIfAbsent(cause, unused -> new TaskContainer(this.plugin));
    }

    public void cancelEndTimers(@NotNull SymptomCause cause) {
        shutdownTasks(this.endTimers.remove(cause));
    }

    private static void shutdownTasks(@Nullable TaskContainer tasks) {
        if (tasks != null) {
            tasks.shutdownTasks();
        }
    }

    /**
     * Stops everything running for the player and leaves the records alone. This goes by what was started, not by
     * the models now loaded, so it also ends what a reload has just removed from its file.
     */
    public void stopEffects() {
        List.copyOf(this.runningSymptoms.keySet()).forEach(cause -> cause.symptom().removeEffects(this, cause.holder()));
        this.endTimers.values().forEach(TaskContainer::shutdownTasks);
        this.endTimers.clear();
    }

    private void transmitDiseasesToNearbyPlayers() {
        List<Disease> contagious = getDiseases().stream().filter(Disease::isContagious).toList();
        if (contagious.isEmpty()) {
            return;
        }
        Location ourLocation = this.player.getLocation();
        Map<OnlinePlayer, Double> distanceMap = new HashMap<>();
        for (Player otherPlayer : this.player.getWorld().getPlayers()) {
            if (otherPlayer.equals(this.player)) {
                continue;
            }
            // Null while their records load, and after a failed load.
            OnlinePlayer other = this.playerManager.getOnlinePlayer(otherPlayer);
            if (other != null) {
                distanceMap.put(other, otherPlayer.getLocation().distanceSquared(ourLocation));
            }
        }

        for (Disease disease : contagious) {
            disease.tryTransmitInfection(this.playerManager.disabledRegions(), distanceMap);
        }
    }

    /** Whether an infection would take hold now: no dose of a vaccine against it took. */
    public boolean isVulnerableTo(@NotNull Disease disease) {
        if (player.hasPermission(Permissions.BYPASS_PERMISSION)) {
            return false;
        }
        return this.playerData.vaccines().values().stream().noneMatch(dose ->
                this.diseaseManager.vaccineRegistry().getFor(dose.vaccineId())
                        .filter(vaccine -> vaccine.isProtected(disease))
                        .filter(vaccine -> vaccine.doseTook(this.player.getUniqueId(), dose))
                        .isPresent());
    }

    public void checkVaccinationStatus() {
        Instant now = Instant.now();
        for (VaccineRecord record : this.playerData.vaccines().values()) {
            if (now.isAfter(record.protectionExpiry())) {
                this.playerData.removeVaccine(record.vaccineId());
            }
        }
    }

    public void checkAndApplyDiseases() {
        Collection<Disease> allDiseases = this.diseaseManager.diseaseRegistry().values();
        Instant now = Instant.now();
        for (Disease disease : allDiseases) {
            if (!isInfectionCheckDue(disease, now)) {
                continue;
            }
            if (!isInfected(disease) && disease.canInfect(this)
                    && Utils.shouldRollPercent(disease.getInfectionChance())) {
                addDisease(disease);
            }
            scheduleNextInfectionCheck(disease, now);
        }
    }

    /**
     * Whether the per-disease {@code check-interval} has elapsed since the last evaluation. Returns
     * {@code true} on the first call for a disease so it is checked immediately on join.
     */
    private boolean isInfectionCheckDue(@NotNull Disease disease, @NotNull Instant now) {
        Instant nextDue = this.nextInfectionCheck.get(disease.id());
        return nextDue == null || !now.isBefore(nextDue);
    }

    /** Advances the next due time for {@code disease} by its configured check interval. */
    private void scheduleNextInfectionCheck(@NotNull Disease disease, @NotNull Instant now) {
        Duration interval = disease.getCheckInterval();
        this.nextInfectionCheck.put(disease.id(), now.plus(interval));
    }

    private void updateTemperature() {
        double temp = this.playerManager.getDefaultTemp();
        for (TempModifier tempModifier : this.playerManager.temperatureModifiers()) {
            temp += tempModifier.getValue(this);
        }
        this.temperature = temp;
    }

    public Player getPlayer() {
        return this.player;
    }

    public boolean isAfk() {
        return this.playerManager.isAfk(this.player);
    }

    public double getTemperature() {
        return this.temperature;
    }

    /** Starts the effects of every disease again, and gives back what dying took from the side effects. */
    public void restoreAfterRespawn() {
        removeDiseaseEffects();
        getDiseases().forEach(disease -> disease.restoreEffects(this));
        activeTreatments().forEach(treatment -> treatment.activeSymptoms(this)
                .forEach(symptom -> symptom.restoreAfterDeath(this)));
    }

    private void removeDiseaseEffects() {
        getDiseases().forEach(disease -> disease.removeEffects(this));
    }

    public boolean addDisease(@NotNull Disease disease) {
        if (isInfected(disease) || !isVulnerableTo(disease)) {
            return false;
        }
        disease.applyTo(this);
        return true;
    }

    /** @return false if the player did not have it */
    public boolean removeDisease(@NotNull Disease disease) {
        if (!isInfected(disease)) {
            return false;
        }
        disease.removeEffects(this);
        this.playerData.removeDisease(disease.id());
        return true;
    }

    public void removeAllDiseases() {
        removeDiseaseEffects();
        this.playerData.clearDiseases();
    }

    public boolean isInfected(@NotNull Disease disease) {
        return this.playerData.hasDisease(disease.id());
    }

    /** Also renews one the player already has. */
    public void addVaccine(@NotNull Vaccine vaccine) {
        this.playerData.addVaccine(new VaccineRecord(vaccine.id(),
                Instant.now().plus(vaccine.data().protectionLength())));
    }

    public void removeAllTreatments() {
        activeTreatments().forEach(treatment -> treatment.removeEffects(this));
        this.playerData.clearTreatments();
    }

    @NotNull
    public List<Disease> getDiseases() {
        return this.diseaseManager.diseaseRegistry().mapIds(this.playerData.diseaseData().keySet()).toList();
    }

    @NotNull
    public List<Vaccine> getVaccines() {
        return this.diseaseManager.vaccineRegistry().mapIds(this.playerData.vaccines().keySet()).toList();
    }

    /** The treatments with a side effect still running. */
    @NotNull
    private List<Treatment> activeTreatments() {
        return this.diseaseManager.treatmentRegistry().mapIds(this.playerData.treatmentData().keySet()).toList();
    }

    @NotNull
    public List<Symptom> flattenActiveSymptoms() {
        return activeSymptoms(getDiseases());
    }

    @NotNull
    public List<Symptom> flattenActiveSideEffects() {
        return activeSymptoms(activeTreatments());
    }

    @NotNull
    private List<Symptom> activeSymptoms(@NotNull Collection<? extends SymptomHolder> holders) {
        return holders.stream().flatMap(holder -> holder.activeSymptoms(this).stream()).toList();
    }

    /** The loaded symptoms with these ids. */
    @NotNull
    public List<Symptom> symptoms(@NotNull Collection<String> ids) {
        return this.diseaseManager.symptomRegistry().mapIds(ids).toList();
    }
}

