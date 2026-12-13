package com.minecraftcitiesnetwork.health.player;

import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.Permissions;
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

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OnlinePlayer {

    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;

    private final Player player;

    private final Map<String, Disease> diseases = new HashMap<>();
    private final Map<String, Vaccine> vaccines = new HashMap<>();
    private final Map<String, Treatment> treatments = new HashMap<>();
    private final KeyValueStore keyValueStore = new KeyValueStore();
    private final KeyValueStore transientKVStore = new KeyValueStore();

    private final PlayerData playerData;

    private double temperature;

    private final Plugin plugin;
    private final Map<Object, TaskContainer> taskContainers = new HashMap<>();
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
        shutdownTasks();
        this.diseases.clear();
        this.treatments.clear();
        this.vaccines.clear();
        this.keyValueStore.clear();
        this.transientKVStore.clear();
        this.nextInfectionCheck.clear();
        for (String id : this.playerData.diseaseData().keySet()) {
            this.diseaseManager.diseaseRegistry().getFor(id).ifPresent(disease -> {
                this.diseases.put(id, disease);
                disease.restoreEffects(this);
            });
        }
        for (String id : this.playerData.treatmentData().keySet()) {
            this.diseaseManager.treatmentRegistry().getFor(id).ifPresent(treatment -> {
                this.treatments.put(id, treatment);
                treatment.restoreEffects(this);
            });
        }
        this.diseaseManager.vaccineRegistry().mapIds(this.playerData.vaccines().keySet())
                .forEach(vaccine -> this.vaccines.put(vaccine.id(), vaccine));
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

    @NotNull
    public TaskContainer getTaskContainer(@NotNull Object holder) {
        return this.taskContainers.computeIfAbsent(holder,
                unused -> new TaskContainer(this.plugin));
    }

    public void shutdownTasks(@NotNull Object holder) {
        TaskContainer container = this.taskContainers.remove(holder);
        if (container != null) {
            container.shutdownTasks();
        }
    }

    public void shutdownTasks() {
        this.taskContainers.values().forEach(TaskContainer::shutdownTasks);
        this.taskContainers.clear();
    }

    private void transmitDiseasesToNearbyPlayers() {
        if (this.diseases.values().stream().noneMatch(Disease::isContagious)) {
            return;
        }
        Location ourLocation = this.player.getLocation();
        World world = this.player.getWorld();
        Map<OnlinePlayer, Double> distanceMap = new HashMap<>();
        for (Player otherPlayer : this.plugin.getServer().getOnlinePlayers()) {
            if (otherPlayer.equals(this.player) || !otherPlayer.getWorld().equals(world)) {
                continue;
            }
            // Null while their records load, and after a failed load.
            OnlinePlayer other = this.playerManager.getOnlinePlayer(otherPlayer);
            if (other != null) {
                distanceMap.put(other, otherPlayer.getLocation().distanceSquared(ourLocation));
            }
        }

        for (Disease disease : this.diseases.values()) {
            disease.tryTransmitInfection(this.playerManager.disabledRegions(), distanceMap);
        }

    }

    public boolean isVulnerableTo(@NotNull Disease disease) {
        if (player.hasPermission(Permissions.BYPASS_PERMISSION)) {
            return false;
        }
        for (Vaccine vaccine : this.vaccines.values()) {
            if (vaccine.isProtected(disease)) {
                return false;
            }
        }
        return true;
    }

    public void checkVaccinationStatus() {
        Instant now = Instant.now();
        for (VaccineRecord record : this.playerData.vaccines().values()) {
            Vaccine vaccine = this.vaccines.get(record.vaccineId());
            if (vaccine != null && now.isAfter(record.protectionExpiry())) {
                removeVaccine(vaccine);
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

    /** Starts the effects of every disease again, as after a respawn. */
    public void restartDiseaseEffects() {
        removeEffects();
        this.diseases.values().forEach(disease -> disease.restoreEffects(this));
    }

    public void removeEffects() {
        this.diseases.values().forEach(disease -> disease.removeEffects(this));
    }

    public boolean addDisease(@NotNull Disease disease) {
        if (this.diseases.containsKey(disease.id()) || !isVulnerableTo(disease)) {
            return false;
        }
        this.diseases.put(disease.id(), disease);
        disease.applyTo(this);
        return true;
    }

    /** @return false if the player did not have it */
    public boolean removeDisease(@NotNull Disease disease) {
        Disease active = this.diseases.remove(disease.id());
        if (active == null) {
            return false;
        }
        active.removeEffects(this);
        this.playerData.removeDisease(disease.id());
        return true;
    }

    public void removeAllDiseases() {
        removeEffects();
        this.diseases.clear();
        this.playerData.clearDiseases();
    }

    public boolean isInfected(@NotNull Disease disease) {
        return this.diseases.containsKey(disease.id());
    }

    /** Also renews one the player already has. */
    public void addVaccine(@NotNull Vaccine vaccine) {
        this.vaccines.put(vaccine.id(), vaccine);
        this.playerData.addVaccine(new VaccineRecord(vaccine.id(),
                Instant.now().plus(vaccine.data().protectionLength())));
    }

    public void removeVaccine(@NotNull Vaccine vaccine) {
        this.vaccines.remove(vaccine.id());
        this.playerData.removeVaccine(vaccine.id());
    }

    public boolean isVaccinated(@NotNull Vaccine vaccine) {
        return this.vaccines.containsKey(vaccine.id());
    }

    public void addTreatment(@NotNull Treatment treatment) {
        this.treatments.put(treatment.id(), treatment);
        this.playerData.addTreatment(treatment.id());
    }

    public void removeAllTreatments() {
        this.treatments.values().forEach(treatment -> treatment.removeEffects(this));
        this.treatments.clear();
        this.playerData.clearTreatments();
    }

    @NotNull
    public Map<String, Disease> getDiseases() {
        return Collections.unmodifiableMap(this.diseases);
    }

    @NotNull
    public Map<String, Treatment> getTreatments() {
        return Collections.unmodifiableMap(this.treatments);
    }

    @NotNull
    public Map<String, Vaccine> getVaccines() {
        return Collections.unmodifiableMap(this.vaccines);
    }

    @NotNull
    public List<Symptom> flattenActiveSymptoms() {
        return activeSymptoms(this.diseases.values());
    }

    @NotNull
    public List<Symptom> flattenActiveSideEffects() {
        return activeSymptoms(this.treatments.values());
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

