package tr.zeltuv.democracy.manager.impl;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.bloodstream.Bloodstream;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.database.PlayerData;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.Optional;

/**
 * Runs the periodic bloodstream decay task and wipes bloodstream data on death.
 */
public class BloodstreamManager implements IManager, Listener {

    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final PluginConfiguration pluginConfiguration;

    private BukkitTask decayTask;

    public BloodstreamManager(
            @Nonnull PlayerManager playerManager,
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull PluginConfiguration pluginConfiguration
    ) {
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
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

    private void scheduleDecayTask(@Nonnull Plugin plugin) {
        long intervalTicks = 20L * this.pluginConfiguration.root().disease().bloodstreamReductionIntervalSeconds();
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
            decayPlayer(onlinePlayer.getPlayerData());
        }
    }

    private void decayPlayer(@Nonnull PlayerData playerData) {
        Map<String, Integer> snapshot = playerData.bloodstream();
        for (Map.Entry<String, Integer> entry : snapshot.entrySet()) {
            String treatmentId = entry.getKey();
            int current = entry.getValue();
            Optional<Treatment> treatment = this.treatmentRegistry.getFor(treatmentId);
            var multiplier = Bloodstream.resolveMultiplier(treatment.orElse(null));
            if (multiplier.isEmpty()) {
                // Treatment no longer opts into the bloodstream (removed, reloaded without a TRM, or unknown id):
                // drop the stale entry so it does not linger forever.
                playerData.setBloodstreamLevel(treatmentId, 0);
                continue;
            }
            int next = Bloodstream.decayOnce(current, multiplier.getAsDouble());
            playerData.setBloodstreamLevel(treatmentId, next);
        }
    }

    @EventHandler
    public void onDeath(@Nonnull PlayerDeathEvent event) {
        Player player = event.getEntity();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return;
        }
        onlinePlayer.getPlayerData().clearBloodstream();
    }
}
