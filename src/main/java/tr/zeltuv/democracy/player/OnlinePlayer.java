/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatMessageType
 *  net.md_5.bungee.api.chat.BaseComponent
 *  net.md_5.bungee.api.chat.TextComponent
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 *  org.bukkit.scheduler.BukkitTask
 *  org.bukkit.util.Vector
 */
package tr.zeltuv.democracy.player;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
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
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;

public class OnlinePlayer {

    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;

    private final Player player;

    private final Map<String, Disease> diseases = new HashMap<>();
    private final KeyValueStore keyValueStore = new KeyValueStore();
    private final PlayerData playerData;

    private double temperature;
    private int sicknessTick = 0;

    private final Plugin plugin;
    private final Map<Object, TaskContainer> taskContainers = new HashMap<>();

    public OnlinePlayer(
            @Nonnull Plugin plugin,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull PlayerManager playerManager,
            @Nonnull Player player,
            @Nonnull PlayerData playerData
    ) {
        this.plugin = plugin;
        this.diseaseManager = diseaseManager;
        this.playerManager = playerManager;
        this.player = player;
        this.playerData = playerData;
        this.temperature = this.getDefaultTemp();
        GameModelRegistry<Disease> diseaseRegistry = diseaseManager.diseaseRegistry();
        var diseaseMap = playerData.diseases()
                .stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toMap(Disease::id, Function.identity()));
        this.diseases.putAll(diseaseMap);
        applyTransientEffects();
    }

    @Nonnull
    public KeyValueStore keyValueStore() {
        return this.keyValueStore;
    }

    public PlayerData getPlayerData() {
        return this.playerData;
    }

    public void tick() {
        updateTemperature();
        transmitDiseasesToNearbyPlayers();
        if (Configuration.CONFIGURATION.getBoolean("toggle-temp-display")) {
            Component component = Configuration.message("temperature-display", false)
                    .replaceText(b -> b.matchLiteral("%temp%").replacement(Utils.format(this.temperature)));
            this.player.sendActionBar(component);
        }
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
                .filter(entity -> entity instanceof Player && !entity.getName().equals(this.player.getName()))
                .map(Player.class::cast)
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

    public void checkAndApplyDiseases() {
        Collection<Disease> allDiseases = this.diseaseManager.diseaseRegistry().values();
        for (Disease disease : allDiseases) {
            if (disease.canInfect(this)) {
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

    public List<String> getHealthCheckMessage() {
        StringJoiner stringJoiner = new StringJoiner(", ");
        this.diseases.forEach((s, disease) -> stringJoiner.add(disease.displayName() + " (" + s + ")"));
        ArrayList<String> strings = new ArrayList<>();
        for (String s2 : Configuration.MESSAGES.getStringList("health-stat", true)) {
            strings.add(s2.replace("%player%", this.player.getName()).replace("%temperature%", Utils.format(this.temperature)).replace("%diseases%", this.diseases.isEmpty() ? "None" : stringJoiner.toString()));
        }
        return strings;
    }

    public Player getPlayer() {
        return this.player;
    }

    public double getTemperature() {
        return this.temperature;
    }

    public void applyTransientEffects() {
        for (Disease disease : this.diseases.values()) {
            disease.applyEffects(this);
        }
    }

    public void removeTransientEffects() {
        for (Disease disease : this.diseases.values()) {
            disease.removeEffects(this);
        }
    }

    private double getDefaultTemp() {
        return this.playerManager.getDefaultTemp();
    }

    public void addDisease(@Nonnull Disease disease) {
        if (this.diseases.containsKey(disease.id())) {
            return;
        }
        this.diseases.put(disease.id(), disease);
        disease.applyEffects(this);
    }

    public void removeDisease(@Nonnull Disease disease) {
        removeDisease(disease.id());
    }

    public void removeDisease(@Nonnull String id) {
        Disease removed = this.diseases.remove(id);
        this.playerData.removeDisease(id);
        if (removed != null) {
            removed.removeEffects(this);
        }
    }

    public void removeAllDiseases() {
        for (Disease disease : this.diseases.values()) {
            disease.removeEffects(this);
        }
        this.diseases.clear();
    }

    public boolean isInfected(@Nonnull Disease disease) {
        return this.diseases.containsKey(disease.getId());
    }

    @Nonnull
    public Map<String, Disease> getDiseases() {
        return Collections.unmodifiableMap(this.diseases);
    }

    @Nonnull
    public List<Symptom> flattenSymptoms() {
        List<Symptom> symptoms = new ArrayList<>();
        for (Disease disease : this.diseases.values()) {
            symptoms.addAll(disease.symptoms());
        }
        return symptoms;
    }
}

