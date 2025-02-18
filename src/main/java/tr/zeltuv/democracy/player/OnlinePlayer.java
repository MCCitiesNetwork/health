package tr.zeltuv.democracy.player;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.Permissions;
import tr.zeltuv.democracy.disease.SymptomHolder;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.database.SymptomHolderData;
import tr.zeltuv.democracy.database.PlayerData;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.TreatmentUtil;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.temperature.TemperatureModifiers;
import tr.zeltuv.democracy.utils.TaskContainer;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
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

    public OnlinePlayer(
            @Nonnull Plugin plugin,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer,
            @Nonnull Player player,
            @Nonnull PlayerData playerData) {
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
        mapDiseases(this.diseaseManager.diseaseRegistry(), this.diseaseManager.symptomRegistry());
        mapTreatments(this.diseaseManager.treatmentRegistry(), this.diseaseManager.symptomRegistry());
        mapVaccines(this.diseaseManager.vaccineRegistry());
    }

    private void mapTreatments(@Nonnull GameModelRegistry<Treatment> treatmentRegistry,
                               @Nonnull GameModelRegistry<Symptom> symptomRegistry) {
        for (SymptomHolderData symptomHolderData : this.playerData.treatmentData().values()) {
            Optional<Treatment> optionalTreatment = treatmentRegistry.getFor(symptomHolderData.modelId());
            if (optionalTreatment.isEmpty()) {
                continue;
            }
            List<Symptom> symptoms = symptomRegistry.mapIds(symptomHolderData.symptoms()).toList();
            Treatment treatment = optionalTreatment.get();
            this.treatments.put(treatment.id(), treatment);
            treatment.applySymptoms(this, symptoms);
            treatment.applyEffects(this);
        }
    }

    private void mapDiseases(@Nonnull GameModelRegistry<Disease> diseaseRegistry,
                             @Nonnull GameModelRegistry<Symptom> symptomRegistry) {
        for (SymptomHolderData symptomHolderData : this.playerData.diseaseData().values()) {
            Optional<Disease> optionalDisease = diseaseRegistry.getFor(symptomHolderData.modelId());
            if (optionalDisease.isEmpty()) {
                continue;
            }
            List<Symptom> symptoms = symptomRegistry.mapIds(symptomHolderData.symptoms()).toList();
            Disease disease = optionalDisease.get();
            this.diseases.put(disease.getId(), disease);
            disease.applySymptoms(this, symptoms);
            disease.applyEffects(this);
        }
    }

    private void mapVaccines(@Nonnull GameModelRegistry<Vaccine> registry) {
        var vaccineMap = registry.mapIds(this.playerData.vaccines().keySet())
                .collect(Collectors.toMap(Vaccine::id, Function.identity()));
        this.vaccines.putAll(vaccineMap);
    }

    @Nonnull
    public KeyValueStore keyValueStore() {
        return this.keyValueStore;
    }

    public KeyValueStore transientKVStore() {
        return this.transientKVStore;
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
        if (Configuration.CONFIGURATION.getBoolean("toggle-temp-display")) {
            Component component = this.messageContainer.messageFor("temperature-display")
                    .replaceText(b -> b.matchLiteral("%temp%").replacement(Utils.format(this.temperature)));
            this.player.sendActionBar(component);
        }
        this.transientKVStore.clear();
    }

    @Nonnull
    public TaskContainer getTaskContainer(@Nonnull Object holder) {
        return this.taskContainers.computeIfAbsent(holder, unused -> new TaskContainer(this.plugin));
    }

    public void shutdownTasks(@Nonnull Object holder) {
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
        Vector vector = diseaseManager.getContagiousArea();
        List<Player> nearbyPlayers = this.player.getNearbyEntities(vector.getX(), vector.getY(), vector.getZ())
                .stream()
                .filter(Player.class::isInstance)
                .map(Player.class::cast)
                .filter(Predicate.not(this.player::equals))
                .toList();

        if (nearbyPlayers.isEmpty()) {
            return;
        }
        for (Player nearbyPlayer : nearbyPlayers) {
            for (Disease disease : this.diseases.values()) {
                if (!disease.isContagious()) {
                    continue;
                }

                OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(nearbyPlayer);
                if (onlinePlayer != null && !onlinePlayer.isInfected(disease)) {
                    disease.tryTransmissionInfection(this.diseaseManager, onlinePlayer);
                }
            }
        }
    }

    public boolean isVulnerableTo(@Nonnull Disease disease) {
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
        for (Disease disease : allDiseases) {
            if (disease.canInfect(this) && Utils.shouldRollPercent(disease.getInfectionChance())) {
                addDisease(disease);
            }
        }
    }

    private void updateTemperature() {
        double temp = this.playerManager.getDefaultTemp();
        for (TempModifier tempModifier : TemperatureModifiers.modifiers()) {
            temp += tempModifier.getValue(this);
        }
        this.temperature = temp;
    }

    public Player getPlayer() {
        return this.player;
    }

    public double getTemperature() {
        return this.temperature;
    }

    public void applyEffects() {
        for (Disease disease : this.diseases.values()) {
            disease.applyEffects(this);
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

    public void addDisease(@Nonnull Disease disease) {
        if (this.diseases.containsKey(disease.id()) || !isVulnerableTo(disease)) {
            return;
        }
        this.diseases.put(disease.id(), disease);
        disease.applyTo(this);
        disease.applyEffects(this);
    }

    public boolean removeDisease(@Nonnull Disease disease) {
        return removeDisease(disease.id()).isPresent();
    }

    @Nonnull
    public Optional<Disease> removeDisease(@Nonnull String id) {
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

    public boolean isInfected(@Nonnull Disease disease) {
        return this.diseases.containsKey(disease.getId());
    }

    public void addVaccine(@Nonnull Vaccine vaccine) {
        removeVaccine(vaccine);
        this.vaccines.put(vaccine.id(), vaccine);
        vaccine.applyTo(this);
    }

    public void removeVaccine(@Nonnull Vaccine vaccine) {
        if (this.vaccines.remove(vaccine.id()) != null) {
            vaccine.removeFrom(this);
        }
    }

    public boolean isVaccinated(@Nonnull Vaccine vaccine) {
        return this.vaccines.containsKey(vaccine.id());
    }

    public void addTreatment(@Nonnull Treatment treatment) {
        this.treatments.put(treatment.id(), treatment);
        this.playerData.addTreatment(treatment.id());
    }

    public void applyTreatment(@Nonnull Treatment treatment, @Nonnull OnlinePlayer applicator) {
        addTreatment(treatment);
        this.diseaseManager.treatmentUtil().applyTreatment(applicator, this, treatment);
    }

    public void removeTreatmentSymptom(@Nonnull String id, String symptomId) {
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

    @Nonnull
    public Map<String, Disease> getDiseases() {
        return Collections.unmodifiableMap(this.diseases);
    }

    @Nonnull
    public Map<String, Treatment> getTreatments() {
        return Collections.unmodifiableMap(this.treatments);
    }

    @Nonnull
    public Map<String, Vaccine> getVaccines() {
        return Collections.unmodifiableMap(this.vaccines);
    }

    @Nonnull
    public List<Symptom> flattenActiveSymptoms() {
        List<Symptom> symptoms = new ArrayList<>();
        for (SymptomHolder symptomHolder : this.diseases.values()) {
            symptoms.addAll(symptomHolder.activeSymptoms(this));
        }
        return symptoms;
    }

    @Nonnull
    public List<Symptom> flattenActiveSideEffects() {
        List<Symptom> symptoms = new ArrayList<>();
        for (SymptomHolder symptomHolder : this.treatments.values()) {
            symptoms.addAll(symptomHolder.activeSymptoms(this));
        }
        return symptoms;
    }
}

