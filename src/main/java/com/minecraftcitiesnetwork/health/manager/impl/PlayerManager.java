package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.disease.DisabledRegions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import io.papermc.paper.util.Tick;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.Nullable;

import com.minecraftcitiesnetwork.health.essentials.AfkChecker;
import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager implements IManager {

    private static final long SAVE_PERIOD_TICKS = Tick.tick().fromDuration(Duration.ofMinutes(10));

    private final Plugin plugin;
    private final DatabaseExecutor databaseExecutor;
    private final PlayerDatabaseAdapter databaseAdapter;
    private final PluginConfiguration pluginConfiguration;
    private final DiseaseManager diseaseManager;
    private final DisabledRegions disabledRegions;
    private final AfkChecker afkChecker;
    private final Map<UUID, OnlinePlayer> users = new ConcurrentHashMap<>();
    private final Set<UUID> failedLoads = ConcurrentHashMap.newKeySet();
    private List<TempModifier> temperatureModifiers = List.of();
    private BukkitTask updateTask;
    private BukkitTask saveTask;

    public PlayerManager(
            @NotNull Plugin plugin,
            @NotNull DatabaseExecutor databaseExecutor,
            @NotNull PlayerDatabaseAdapter databaseAdapter,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull DiseaseManager diseaseManager,
            @NotNull DisabledRegions disabledRegions,
            @NotNull AfkChecker afkChecker
    ) {
        this.plugin = plugin;
        this.databaseExecutor = databaseExecutor;
        this.databaseAdapter = databaseAdapter;
        this.pluginConfiguration = pluginConfiguration;
        this.diseaseManager = diseaseManager;
        this.disabledRegions = disabledRegions;
        this.afkChecker = afkChecker;
    }

    public boolean isAfk(@NotNull Player player) {
        return this.afkChecker.isAfk(player);
    }

    @NotNull
    public DisabledRegions disabledRegions() {
        return this.disabledRegions;
    }

    @NotNull
    public List<TempModifier> temperatureModifiers() {
        return this.temperatureModifiers;
    }

    public void setTemperatureModifiers(@NotNull List<TempModifier> temperatureModifiers) {
        this.temperatureModifiers = temperatureModifiers;
    }

    @Override
    public void load(@NotNull Plugin plugin) {
        BukkitScheduler scheduler = plugin.getServer().getScheduler();
        this.updateTask = scheduler.runTaskTimer(plugin, this::tickPlayers, 0, 20L);
        this.saveTask = scheduler.runTaskTimer(plugin, this::saveAllPlayers, SAVE_PERIOD_TICKS, SAVE_PERIOD_TICKS);
        plugin.getServer().getOnlinePlayers().forEach(this::loadUser);
    }

    private void tickPlayers() {
        Collection<OnlinePlayer> onlinePlayers = onlinePlayers();
        onlinePlayers.forEach(OnlinePlayer::tickStart);
        onlinePlayers.forEach(OnlinePlayer::tickMiddle);
        onlinePlayers.forEach(OnlinePlayer::tickEnd);
    }

    private void saveAllPlayers() {
        List<PlayerData> copy = this.users.values().stream()
                .map(OnlinePlayer::getPlayerData)
                .map(PlayerData::new)
                .toList();
        this.databaseExecutor.run(() -> this.databaseAdapter.savePlayerData(copy), "Failed to save online players");
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        saveAllPlayers();
        this.users.values().forEach(OnlinePlayer::reload);
    }

    /** Saves on the calling thread. Queued saves must have finished first, or an older one could win. */
    @Override
    public void unload() {
        if (this.updateTask == null) {
            return;
        }
        this.saveTask.cancel();
        this.updateTask.cancel();
        this.databaseAdapter.savePlayerData(
                this.users.values().stream().map(OnlinePlayer::getPlayerData).toList());
        // The server saves players after this, and a glow saved with them would outlast its disease.
        this.users.values().forEach(OnlinePlayer::stopEffects);
    }

    /** Saves a leaving player and stops everything running for them. */
    public void endSession(@NotNull Player player) {
        this.failedLoads.remove(player.getUniqueId());
        OnlinePlayer onlinePlayer = this.users.get(player.getUniqueId());
        if (onlinePlayer == null) {
            return;
        }
        PlayerData copy = new PlayerData(onlinePlayer.getPlayerData());
        this.databaseExecutor.run(() -> this.databaseAdapter.savePlayerData(copy),
                "Failed to save player data for player: " + player.getName());
        onlinePlayer.stopEffects();
        this.users.remove(player.getUniqueId());
    }

    /** @return null while their records load, and after a failed load until they rejoin */
    @Nullable
    public OnlinePlayer getOnlinePlayer(@NotNull Player player) {
        return this.users.get(player.getUniqueId());
    }

    /** Whether {@link #getOnlinePlayer} will stay null until the player rejoins. */
    public boolean loadFailed(@NotNull Player player) {
        return this.failedLoads.contains(player.getUniqueId());
    }

    /**
     * Loads a player's records and starts their session.
     *
     * <p>No session is created when the records cannot be read: an empty one would later be saved over the
     * player's real records. Nor when the player left meanwhile, even if they have since rejoined: that join
     * loads its own.
     */
    public void loadUser(@NotNull Player player) {
        UUID playerUuid = player.getUniqueId();
        this.databaseExecutor.load(() -> this.databaseAdapter.getPlayerData(playerUuid),
                playerData -> startSession(player, playerData),
                "Failed to start a Health session for " + playerUuid + "; they need to rejoin")
                .whenComplete((unused, failure) -> {
                    if (failure != null) {
                        this.failedLoads.add(playerUuid);
                    }
                });
    }

    private void startSession(@NotNull Player player, @NotNull PlayerData playerData) {
        // After a rejoin the server knows them by another Player.
        if (this.plugin.getServer().getPlayer(player.getUniqueId()) != player) {
            return;
        }
        OnlinePlayer onlinePlayer = new OnlinePlayer(this.plugin, this.diseaseManager, this, player, playerData);
        this.users.put(playerData.uuid(), onlinePlayer);
        onlinePlayer.reload();
    }

    @NotNull
    public Collection<OnlinePlayer> onlinePlayers() {
        return List.copyOf(this.users.values());
    }

    public double getDefaultTemp() {
        return this.pluginConfiguration.root().temperature().defaultTemperature();
    }
}

