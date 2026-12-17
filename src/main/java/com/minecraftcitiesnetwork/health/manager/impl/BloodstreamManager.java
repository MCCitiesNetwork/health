package com.minecraftcitiesnetwork.health.manager.impl;

import io.papermc.paper.util.Tick;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.bloodstream.Bloodstream;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import java.util.Optional;


/**
 * Runs the periodic bloodstream decay task and wipes bloodstream data on death.
 */
public class BloodstreamManager implements IManager, Listener {

    private final PlayerManager playerManager;
    private final DiseaseManager diseaseManager;
    private final PluginConfiguration pluginConfiguration;

    private BukkitTask decayTask;

    public BloodstreamManager(
            @NotNull PlayerManager playerManager,
            @NotNull DiseaseManager diseaseManager,
            @NotNull PluginConfiguration pluginConfiguration
    ) {
        this.playerManager = playerManager;
        this.diseaseManager = diseaseManager;
        this.pluginConfiguration = pluginConfiguration;
    }

    @Override
    public void load(Plugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        scheduleDecayTask(plugin);
    }

    @Override
    public void unload() {
        cancelDecayTask();
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        cancelDecayTask();
        scheduleDecayTask(plugin);
    }

    private void scheduleDecayTask(@NotNull Plugin plugin) {
        int intervalTicks = Tick.tick()
                .fromDuration(this.pluginConfiguration.root().disease().bloodstreamReductionInterval());
        this.decayTask = plugin.getServer().getScheduler()
                .runTaskTimer(plugin, this::decayAll, intervalTicks, intervalTicks);
    }

    private void cancelDecayTask() {
        if (this.decayTask != null) {
            this.decayTask.cancel();
            this.decayTask = null;
        }
    }

    private void decayAll() {
        for (OnlinePlayer onlinePlayer : this.playerManager.onlinePlayers()) {
            decay(onlinePlayer.getPlayerData());
        }
    }

    void decay(@NotNull PlayerData playerData) {
        boolean safeToPrune = this.diseaseManager.treatmentsSafeToPrune();
        playerData.bloodstream().forEach((treatmentId, amount) -> {
            Optional<Treatment> treatment = this.diseaseManager.treatmentRegistry().getFor(treatmentId);
            if (treatment.isEmpty() && !safeToPrune) {
                // Its file may only have failed to load: keep the level until the treatments load in full.
                return;
            }
            // Gone from the files, or no longer tracked in the blood: what is left must not linger forever.
            int remaining = treatment.map(known -> known.data().treatmentReductionMultiplier())
                    .map(multiplier -> Bloodstream.decayOnce(amount, multiplier))
                    .orElse(0);
            playerData.setBloodstreamLevel(treatmentId, remaining);
        });
    }

    @EventHandler
    public void onDeath(@NotNull PlayerDeathEvent event) {
        Player player = event.getEntity();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        onlinePlayer.getPlayerData().clearBloodstream();
    }
}
