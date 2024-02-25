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
package tr.zeltuv.democracy.cache;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.PlayerData;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.infection.BiomeInfection;
import tr.zeltuv.democracy.disease.infection.TemperatureInfection;
import tr.zeltuv.democracy.temperature.ModifierEnum;
import tr.zeltuv.democracy.utils.Utils;

public class OnlinePlayer {
    private Player player;
    private double temperature;
    private List<ModifierEnum> tempModifiers = new CopyOnWriteArrayList<ModifierEnum>();
    private Map<String, Disease> diseases = new ConcurrentHashMap<String, Disease>();
    private PlayerData playerData;
    private BukkitTask task;
    private int sicknessTick = 0;

    public OnlinePlayer(Player player, PlayerData playerData) {
        this.player = player;
        this.playerData = playerData;
        this.temperature = this.getDefaultTemp();
        this.tempModifiers.addAll(Arrays.asList(ModifierEnum.values()));
        this.start();
        List<Disease> diseases = playerData.getDiseases().stream().map(s -> DiseasePlugin.get().diseaseManager.getAllDiseases().get(s)).toList();
        diseases.forEach(disease -> disease.infect(this, false));
    }

    public PlayerData getPlayerData() {
        return this.playerData;
    }

    private void start() {
        this.task = new BukkitRunnable() {
            int i = 0;
            int biomeCheckDelay = Configuration.CONFIGURATION.getInt("check-biome-diseases");
            int c = 0;

            public void run() {
                OnlinePlayer.this.tick();
                if (this.c >= this.biomeCheckDelay) {
                    OnlinePlayer.this.checkBiome();
                    this.c = 0;
                } else {
                    ++this.c;
                }
                if (this.i > 2) {
                    OnlinePlayer.this.checkTemperature();
                    this.i = 0;
                } else {
                    ++this.i;
                }
            }
        }.runTaskTimer((Plugin) DiseasePlugin.get(), 0L, 20L);
    }

    private void tick() {
        this.updateTemperature();
        this.checkContagious();
        this.tickSickness();
        if (Configuration.CONFIGURATION.getBoolean("toggle-temp-display")) {
            this.player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent) new TextComponent(Configuration.getMessage("temperature-display", false).replace("%temp%", Utils.format(this.temperature))));
        }
    }

    private void checkContagious() {
        DiseasePlugin plugin = DiseasePlugin.get();
        Vector vector = plugin.diseaseManager.getContagiousArea();
        List<Player> nearbyPlayers = this.player.getNearbyEntities(vector.getX(), vector.getY(), vector.getZ()).stream().filter(entity -> entity instanceof Player && !entity.getName().equals(this.player.getName())).map(entity -> (Player) entity).toList();

        if (nearbyPlayers.size() == 0) {
            return;
        }
        for (Player nearbyPlayer : nearbyPlayers) {

            for (Disease value : this.diseases.values()) {
                if(value.getId().equals("cholera")) {
                }
                if(!value.isContagious())
                    continue;
                if (!value.checkRandomContagious())
                    continue;

                OnlinePlayer onlinePlayer = plugin.userManager.getUsers().get(nearbyPlayer);
                if (onlinePlayer.diseases.containsKey(value.getId())) continue;
                value.infectOnChance(onlinePlayer);
            }
        }
    }

    private void checkTemperature() {
        for (TemperatureInfection value : DiseasePlugin.get().diseaseManager.getTemperatureDiseases().values()) {
            if (!value.canBeInfected(this)) continue;
            value.infectOnChance(this);
        }
    }

    private void checkBiome() {
        for (BiomeInfection value : DiseasePlugin.get().diseaseManager.getBiomeDiseases().values()) {
            if (!value.getBiomes().contains(this.player.getLocation().getBlock().getBiome())) continue;
            value.infectOnChance(this);
        }
    }

    private void tickSickness() {
        ++this.sicknessTick;
        for (Disease disease : this.diseases.values()) {
            disease.getSickSounds().forEach((soundWrapper, integer) -> {
                if (this.sicknessTick % integer == 0) {
                    this.player.getWorld().playSound(this.player.getLocation(), soundWrapper.getSound(), (float) soundWrapper.getYaw(), (float) soundWrapper.getPitch());
                }
            });
            disease.tick(this, this.sicknessTick);
        }
    }

    private void updateTemperature() {
        double temp = DiseasePlugin.get().userManager.getDefaultTemp();
        for (ModifierEnum tempModifier : this.tempModifiers) {
            temp += tempModifier.getModifier().getValue(this.player);
        }
        this.temperature = temp;
    }

    public List<String> getHealthCheckMessage() {
        StringJoiner stringJoiner = new StringJoiner(", ");
        this.diseases.forEach((s, disease) -> stringJoiner.add(disease.getDisplayName() + " (" + s + ")"));
        ArrayList<String> strings = new ArrayList<String>();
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
        for (Disease value : this.diseases.values()) {
            value.cure(this, false);
        }
        this.task.cancel();
    }

    private double getDefaultTemp() {
        return DiseasePlugin.get().userManager.getDefaultTemp();
    }

    public Map<String, Disease> getDiseases() {
        return this.diseases;
    }
}

