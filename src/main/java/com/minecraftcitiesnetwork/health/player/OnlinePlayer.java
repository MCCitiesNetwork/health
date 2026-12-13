package com.minecraftcitiesnetwork.health.player;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.bloodstream.Bloodstream;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.database.SymptomHolderData;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.EffectSource;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.TaskContainer;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class OnlinePlayer {

    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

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
            @NotNull MessageContainer messageContainer,
            @NotNull Player player,
            @NotNull PlayerData playerData) {
        this.plugin = plugin;
        this.diseaseManager = diseaseManager;
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.player = player;
        this.playerData = playerData;
        this.temperature = this.getDefaultTemp();
    }

    public void reload() {
        shutdownTasks();
        this.diseases.clear();
        this.vaccines.clear();
        this.keyValueStore.clear();
        this.transientKVStore.clear();
        this.nextInfectionCheck.clear();
        mapDiseases(this.diseaseManager.diseaseRegistry(), this.diseaseManager.symptomRegistry());
        mapTreatments(this.diseaseManager.treatmentRegistry(),
                this.diseaseManager.symptomRegistry());
        mapVaccines(this.diseaseManager.vaccineRegistry());
    }

    private void mapTreatments(@NotNull GameModelRegistry<Treatment> treatmentRegistry,
                               @NotNull GameModelRegistry<Symptom> symptomRegistry) {
        for (SymptomHolderData symptomHolderData : this.playerData.treatmentData().values()) {
            Optional<Treatment> optionalTreatment = treatmentRegistry.getFor(symptomHolderData.modelId());
            if (optionalTreatment.isEmpty()) {
                continue;
            }
            List<Symptom> symptoms = symptomRegistry.mapIds(symptomHolderData.symptoms()).toList();
            Treatment treatment = optionalTreatment.get();
            this.treatments.put(treatment.id(), treatment);
            treatment.applySymptoms(this, symptoms);
            treatment.applyEffects(this, EffectSource.RESTORED);
            this.diseaseManager.treatmentUtil()
                    .scheduleRemovalForRestoredSideEffects(this, treatment, symptoms);
        }
    }

    private void mapDiseases(@NotNull GameModelRegistry<Disease> diseaseRegistry,
                             @NotNull GameModelRegistry<Symptom> symptomRegistry) {
        for (SymptomHolderData symptomHolderData : this.playerData.diseaseData().values()) {
            Optional<Disease> optionalDisease = diseaseRegistry.getFor(symptomHolderData.modelId());
            if (optionalDisease.isEmpty()) {
                continue;
            }
            List<Symptom> symptoms = symptomRegistry.mapIds(symptomHolderData.symptoms()).toList();
            Disease disease = optionalDisease.get();
            this.diseases.put(disease.getId(), disease);
            disease.applySymptoms(this, symptoms);
            disease.applyEffects(this, EffectSource.RESTORED);
        }
    }

    private void mapVaccines(@NotNull GameModelRegistry<Vaccine> registry) {
        var vaccineMap = registry.mapIds(this.playerData.vaccines().keySet())
                .collect(Collectors.toMap(Vaccine::id, Function.identity()));
        this.vaccines.putAll(vaccineMap);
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
            disease.tryTransmitInfection(this.diseaseManager, distanceMap);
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
        List<Vaccine> vaccineList = new ArrayList<>(this.vaccines.values());
        for (Vaccine vaccine : vaccineList) {
            if (vaccine.removeIfInvalid(this)) {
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
            if (disease.canInfect(this) && Utils.shouldRollPercent(disease.getInfectionChance())) {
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
        Instant nextDue = this.nextInfectionCheck.get(disease.getId());
        return nextDue == null || !now.isBefore(nextDue);
    }

    /** Advances the next due time for {@code disease} by its configured check interval. */
    private void scheduleNextInfectionCheck(@NotNull Disease disease, @NotNull Instant now) {
        Duration interval = disease.getCheckInterval();
        this.nextInfectionCheck.put(disease.getId(), now.plus(interval));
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

    @NotNull
    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public boolean isAfk() {
        return this.playerManager.isAfk(this.player);
    }

    public double getTemperature() {
        return this.temperature;
    }

    public void applyEffects(@NotNull EffectSource source) {
        for (Disease disease : this.diseases.values()) {
            disease.applyEffects(this, source);
        }
    }

    public void removeEffects() {
        for (Disease disease : this.diseases.values()) {
            disease.removeEffects(this);
        }
    }

    private double getDefaultTemp() {
        return this.playerManager.getDefaultTemp();
    }

    public boolean addDisease(@NotNull Disease disease) {
        if (this.diseases.containsKey(disease.id()) || !isVulnerableTo(disease)) {
            return false;
        }
        this.diseases.put(disease.id(), disease);
        disease.applyTo(this);
        disease.applyEffects(this, EffectSource.NEW);
        return true;
    }

    public boolean removeDisease(@NotNull Disease disease) {
        return removeDisease(disease.id()).isPresent();
    }

    @NotNull
    public Optional<Disease> removeDisease(@NotNull String id) {
        Optional<Disease> removed = Optional.ofNullable(this.diseases.remove(id));
        this.playerData.removeDisease(id);
        removed.ifPresent(disease -> disease.removeFrom(this));
        return removed;
    }

    public void removeAllDiseases() {
        this.diseases.values().forEach(disease -> disease.removeFrom(this));
        this.diseases.clear();
        this.playerData.clearDiseases();
    }

    public boolean isInfected(@NotNull Disease disease) {
        return this.diseases.containsKey(disease.getId());
    }

    public void addVaccine(@NotNull Vaccine vaccine) {
        removeVaccine(vaccine);
        this.vaccines.put(vaccine.id(), vaccine);
        vaccine.applyTo(this);
    }

    public void removeVaccine(@NotNull Vaccine vaccine) {
        if (this.vaccines.remove(vaccine.id()) != null) {
            vaccine.removeFrom(this);
        }
    }

    public boolean isVaccinated(@NotNull Vaccine vaccine) {
        return this.vaccines.containsKey(vaccine.id());
    }

    public void addTreatment(@NotNull Treatment treatment) {
        this.treatments.put(treatment.id(), treatment);
        this.playerData.addTreatment(treatment.id());
    }

    public void applyTreatment(@NotNull Treatment treatment, @NotNull OnlinePlayer applicator) {
        if (Bloodstream.resolveMultiplier(treatment).isPresent()) {
            int dose = this.playerManager.pluginConfiguration().root().disease().bloodstreamDoseUnits();
            int current = this.playerData.bloodstreamLevel(treatment.id());
            int next = Bloodstream.addDose(current, dose);
            this.playerData.setBloodstreamLevel(treatment.id(), next);
            if (Bloodstream.isBonk(next, Bloodstream.resolveBonkUnits(treatment))) {
                bonk(treatment, applicator);
                return;
            }
        }
        addTreatment(treatment);
        this.diseaseManager.treatmentUtil().applyTreatment(applicator, this, treatment);
        announceTreatment(treatment, applicator, "treatment.administered-self",
                "treatment.received-other", "treatment.administered-other");
    }

    /**
     * Tells whoever needs to know about {@code treatment}. When this player applied it themselves
     * only {@code selfKey} is sent; otherwise the recipient gets {@code recipientKey} and the
     * applicator {@code applicatorKey}. Every key may use {@code <treatment>}, and the two
     * others-involved keys additionally get {@code <actor>} and {@code <target>} respectively.
     */
    private void announceTreatment(
            @NotNull Treatment treatment,
            @NotNull OnlinePlayer applicator,
            @NotNull String selfKey,
            @NotNull String recipientKey,
            @NotNull String applicatorKey
    ) {
        TagResolver treatmentName = Placeholder.component("treatment", treatment.displayName());
        if (this.equals(applicator)) {
            this.player.sendMessage(this.messageContainer.prefixedTemplate(selfKey, treatmentName));
            return;
        }
        this.player.sendMessage(this.messageContainer.prefixedTemplate(recipientKey, treatmentName,
                Placeholder.component("actor", applicator.getPlayer().name())));
        applicator.getPlayer().sendMessage(this.messageContainer.prefixedTemplate(applicatorKey, treatmentName,
                Placeholder.component("target", this.player.name())));
    }

    private void bonk(@NotNull Treatment treatment, @NotNull OnlinePlayer applicator) {
        announceTreatment(treatment, applicator,
                "treatment.bonk.self", "treatment.bonk.victim", "treatment.bonk.applicator");
        this.player.damage(overdoseDamage(this.player), overdoseSource(this, applicator));
    }

    /**
     * {@link DamageType#GENERIC_KILL} bypasses armour, effects and invulnerability, so the overdose
     * does not need a damage value large enough to overwhelm them — armour durability loss scales
     * with the damage dealt, which is what previously destroyed the victim's gear.
     *
     * <p>When someone else administers the dose they are set as both the causing and the direct
     * entity: plugins that track combat listen for {@code EntityDamageByEntityEvent}, which the
     * server only raises for a source carrying a direct entity. Self-inflicted overdoses stay
     * unattributed — naming the victim as their own damager is what confused those plugins before.
     */
    @NotNull
    static DamageSource overdoseSource(@NotNull OnlinePlayer victim, @NotNull OnlinePlayer applicator) {
        DamageSource.Builder source = DamageSource.builder(DamageType.GENERIC_KILL);
        if (victim.equals(applicator)) {
            return source.build();
        }
        Player applicatorPlayer = applicator.getPlayer();
        return source.withCausingEntity(applicatorPlayer).withDirectEntity(applicatorPlayer).build();
    }

    /** Exactly enough to kill through {@link #overdoseSource}, and never a no-op zero. */
    static double overdoseDamage(@NotNull Player victim) {
        return Math.max(victim.getHealth() + victim.getAbsorptionAmount(), 1.0D);
    }

    public void removeTreatmentSymptom(@NotNull String id, String symptomId) {
        Treatment treatment = this.treatments.remove(id);
        if (treatment != null) {
            treatment.removeEffects(this);
        }
        this.playerData.removeTreatment(id);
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
        List<Symptom> symptoms = new ArrayList<>();
        for (SymptomHolder symptomHolder : this.diseases.values()) {
            symptoms.addAll(symptomHolder.activeSymptoms(this));
        }
        return symptoms;
    }

    @NotNull
    public List<Symptom> flattenActiveSideEffects() {
        List<Symptom> symptoms = new ArrayList<>();
        for (SymptomHolder symptomHolder : this.treatments.values()) {
            symptoms.addAll(symptomHolder.activeSymptoms(this));
        }
        return symptoms;
    }
}

