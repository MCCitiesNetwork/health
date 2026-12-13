package com.minecraftcitiesnetwork.health.manager.impl;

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
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager implements IManager {

    private static final long SAVE_PERIOD_TICKS = Tick.tick().fromDuration(Duration.ofMinutes(10));

    private final Plugin plugin;
    private final DatabaseExecutor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final PlayerDatabaseAdapter databaseAdapter;
    private final PluginConfiguration pluginConfiguration;
    private final DiseaseManager diseaseManager;
    private final MessageContainer messageContainer;
    private final AfkChecker afkChecker;
    private final Map<UUID, OnlinePlayer> users = new ConcurrentHashMap<>();
    private List<TempModifier> temperatureModifiers;
    private BukkitTask updateTask;
    private BukkitTask saveTask;

    public PlayerManager(
            @NotNull Plugin plugin,
            @NotNull DatabaseExecutor databaseExecutor,
            @NotNull Executor mainThreadExecutor,
            @NotNull PlayerDatabaseAdapter databaseAdapter,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull DiseaseManager diseaseManager,
            @NotNull MessageContainer messageContainer,
            @NotNull AfkChecker afkChecker,
            @NotNull List<TempModifier> temperatureModifiers
    ) {
        this.plugin = plugin;
        this.databaseExecutor = databaseExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.databaseAdapter = databaseAdapter;
        this.pluginConfiguration = pluginConfiguration;
        this.diseaseManager = diseaseManager;
        this.messageContainer = messageContainer;
        this.afkChecker = afkChecker;
        this.temperatureModifiers = temperatureModifiers;
    }

    public boolean isAfk(@NotNull Player player) {
        return this.afkChecker.isAfk(player);
    }

    @NotNull
    public PluginConfiguration pluginConfiguration() {
        return this.pluginConfiguration;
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
        plugin.getServer().getOnlinePlayers().forEach(player -> loadUser(player.getUniqueId()));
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
    }

    /** Saves a leaving player and stops everything running for them. */
    public void endSession(@NotNull Player player) {
        OnlinePlayer onlinePlayer = this.users.get(player.getUniqueId());
        if (onlinePlayer == null) {
            return;
        }
        // Copied first: removing the effects also clears the symptoms from the live data.
        PlayerData copy = new PlayerData(onlinePlayer.getPlayerData());
        this.databaseExecutor.run(() -> this.databaseAdapter.savePlayerData(copy),
                "Failed to save player data for player: " + player.getName());
        onlinePlayer.removeEffects();
        onlinePlayer.shutdownTasks();
        this.users.remove(player.getUniqueId());
    }

    /** @return session or null while async join load is in progress (not the same as Cloud rejecting an invalid player name). */
    @Nullable
    public OnlinePlayer getOnlinePlayer(@NotNull Player player) {
        return this.users.get(player.getUniqueId());
    }

    /**
     * Loads a player's records and starts their session.
     *
     * @return fails when the records could not be read or the player left meanwhile. No session is
     *         created then: an empty one would later be saved over the player's real records.
     */
    @NotNull
    public CompletableFuture<OnlinePlayer> loadUser(@NotNull UUID playerUuid) {
        return this.databaseExecutor.supply(() -> this.databaseAdapter.getPlayerData(playerUuid),
                        "Failed to load player data for " + playerUuid
                                + "; they have no Health session until they rejoin")
                .thenApplyAsync(this::startSession, this.mainThreadExecutor);
    }

    @NotNull
    private OnlinePlayer startSession(@NotNull PlayerData playerData) {
        Player player = this.plugin.getServer().getPlayer(playerData.uuid());
        if (player == null) {
            throw new IllegalStateException("Player left while their records were loading: " + playerData.uuid());
        }
        OnlinePlayer onlinePlayer = new OnlinePlayer(this.plugin, this.diseaseManager, this, this.messageContainer,
                player, playerData);
        this.users.put(playerData.uuid(), onlinePlayer);
        onlinePlayer.reload();
        return onlinePlayer;
    }

    @NotNull
    public Collection<OnlinePlayer> onlinePlayers() {
        return List.copyOf(this.users.values());
    }

    public double getDefaultTemp() {
        return this.pluginConfiguration.root().temperature().defaultTemperature();
    }
}

