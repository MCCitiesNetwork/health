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
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.temperature.ModifierEnum;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.model.SoundData;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class OnlinePlayer {

    private final Plugin plugin;
    private final DiseaseManager diseaseManager;
    private final UserManager userManager;

    private final Player player;

    private final List<ModifierEnum> tempModifiers = new CopyOnWriteArrayList<>();
    private final Map<String, Disease> diseases = new ConcurrentHashMap<>();
    private final KeyValueStore keyValueStore = new KeyValueStore();
    private final PlayerData playerData;

    private double temperature;
    private BukkitTask task;
    private int sicknessTick = 0;

    public OnlinePlayer(
            @Nonnull Plugin plugin,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull UserManager userManager,
            @Nonnull Player player,
            @Nonnull PlayerData playerData
    ) {
        this.diseaseManager = diseaseManager;
        this.userManager = userManager;
        this.plugin = plugin;
        this.player = player;
        this.playerData = playerData;
        this.temperature = this.getDefaultTemp();
        this.tempModifiers.addAll(Arrays.asList(ModifierEnum.values()));
        start();
        GameModelRegistry<Disease> diseaseRegistry = diseaseManager.diseaseRegistry();
        playerData.diseases()
                .stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(disease -> disease.infect(this, false));
    }

    @Nonnull
    public KeyValueStore keyValueStore() {
        return this.keyValueStore;
    }

    public PlayerData getPlayerData() {
        return this.playerData;
    }

    private void start() {
        this.task = this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, this::tick, 0L, 20L);
    }

    private void tick() {
        this.updateTemperature();
        this.checkContagious();
        this.tickSickness();
        if (Configuration.CONFIGURATION.getBoolean("toggle-temp-display")) {
            Component component = Configuration.message("temperature-display", false)
                    .replaceText(b -> b.matchLiteral("%temp%").replacement(Utils.format(this.temperature)));
            this.player.sendActionBar(component);
        }
    }

    private void checkContagious() {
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

                OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(nearbyPlayer);
                if (!onlinePlayer.diseases.containsKey(disease.getId())) {
                    disease.rollInfectionSpread(this.diseaseManager, onlinePlayer);
                }
            }
        }
    }

    public void checkAndApplyInfections() {
        Collection<Disease> allDiseases = this.diseaseManager.diseaseRegistry().values();
        for (Disease disease : allDiseases) {
            if (disease.canInfect(this)) {
                disease.infect(this);
            }
        }
    }

    private void tickSickness() {
        ++this.sicknessTick;
        for (Disease disease : this.diseases.values()) {
            for (SoundData sound : disease.getSickSounds()) {
                int interval = sound.intervalTicks();
                if (this.sicknessTick % interval != 0) {
                    return;
                }
                World world = this.player.getWorld();
                world.playSound(this.player.getLocation(), sound.sound(), sound.yaw(), sound.pitch());
            }
            disease.tick(this, this.sicknessTick);
        }
    }

    private void updateTemperature() {
        double temp = this.userManager.getDefaultTemp();
        for (ModifierEnum tempModifier : this.tempModifiers) {
            temp += tempModifier.getModifier().getValue(this.player);
        }
        this.temperature = temp;
    }

    public List<String> getHealthCheckMessage() {
        StringJoiner stringJoiner = new StringJoiner(", ");
        this.diseases.forEach((s, disease) -> stringJoiner.add(disease.getDisplayName() + " (" + s + ")"));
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

    public List<ModifierEnum> getTempModifiers() {
        return this.tempModifiers;
    }

    public void stop() {
        if (this.task.isCancelled()) {
            return;
        }
        for (Disease value : this.diseases.values()) {
            value.cure(this, false);
        }
        this.task.cancel();
    }

    private double getDefaultTemp() {
        return this.userManager.getDefaultTemp();
    }

    public void removeDisease(@Nonnull Disease disease) {
        this.diseases.remove(disease.getId());
        this.playerData.removeDisease(disease.getId());
    }

    public boolean isInfected(@Nonnull Disease disease) {
        return this.diseases.containsKey(disease.getId());
    }

    public Map<String, Disease> getDiseases() {
        return Map.copyOf(this.diseases);
    }
}

