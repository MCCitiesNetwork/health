package com.minecraftcitiesnetwork.health.manager.impl;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import io.papermc.paper.util.Tick;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.temperature.TemperatureModifiers;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.player.NoOpPlayerFactory;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.player.PlayerFactory;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PlayerManager implements IManager {

    private static final long SAVE_PERIOD_TICKS = Tick.tick()
            .fromDuration(Duration.of(600, ChronoUnit.SECONDS));

    private long saveIntervalTicks;
    private final Plugin plugin;
    private PlayerFactory playerFactory;
    private final Executor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final PlayerDatabaseAdapter databaseAdapter;
    private final PluginConfiguration pluginConfiguration;
    private final TemperatureModifiers temperatureModifiers;
    private final EssentialsManager essentialsManager;
    private final Map<UUID, OnlinePlayer> users = new ConcurrentHashMap<>();
    private double defaultTemp;
    private BukkitTask updateTask;
    private BukkitTask saveTask;

    public PlayerManager(
            @NotNull Plugin plugin,
            @NotNull Executor databaseExecutor,
            @NotNull Executor mainThreadExecutor,
            @NotNull PlayerDatabaseAdapter databaseAdapter,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull TemperatureModifiers temperatureModifiers,
            @NotNull EssentialsManager essentialsManager
    ) {
        this.plugin = plugin;
        this.databaseExecutor = databaseExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.playerFactory = new NoOpPlayerFactory();
        this.databaseAdapter = databaseAdapter;
        this.pluginConfiguration = pluginConfiguration;
        this.temperatureModifiers = temperatureModifiers;
        this.essentialsManager = essentialsManager;
    }

    public boolean isAfk(@NotNull Player player) {
        return this.essentialsManager.isAfk(player);
    }

    @NotNull
    public PluginConfiguration pluginConfiguration() {
        return this.pluginConfiguration;
    }

    @NotNull
    public List<TempModifier> temperatureModifiers() {
        return this.temperatureModifiers.modifiers();
    }

    public void setPlayerFactory(@NotNull PlayerFactory playerFactory) {
        this.playerFactory = Objects.requireNonNull(playerFactory);
    }

    @Override
    public void load(Plugin plugin) {
        this.saveIntervalTicks = SAVE_PERIOD_TICKS;
        this.loadConfig();
        if (this.updateTask == null) {
            this.updateTask = new PlayerUpdateTask(this).scheduleTask(plugin);
        }
        if (this.saveTask == null) {
            BukkitScheduler scheduler = this.plugin.getServer().getScheduler();
            this.saveTask = scheduler.runTaskTimer(plugin,
                    this::saveAllPlayers,
                    this.saveIntervalTicks,
                    this.saveIntervalTicks);
        }
        plugin.getServer().getOnlinePlayers().forEach(player -> getOrLoadUser(player.getUniqueId(), true));
    }

    private void saveAllPlayers() {
        List<PlayerData> copy = this.users.values().stream()
                .map(OnlinePlayer::getPlayerData)
                .map(PlayerData::new)
                .toList();
        logFailure(CompletableFuture.runAsync(() -> this.databaseAdapter.savePlayerData(copy), this.databaseExecutor),
                "Failed to save online players");
    }

    private void logFailure(@NotNull CompletableFuture<?> work, @NotNull String message) {
        work.whenComplete((unused, exception) -> {
            if (exception != null) {
                this.plugin.getLogger().log(Level.SEVERE, message, exception);
            }
        });
    }

    private void blockSaveAllPlayers() {
        var playerData = this.users.values().stream().map(OnlinePlayer::getPlayerData).toList();
        this.databaseAdapter.savePlayerData(playerData);
    }

    public void loadConfig() {
        this.defaultTemp = this.pluginConfiguration.root().temperature().defaultTemperature();
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        this.saveIntervalTicks = SAVE_PERIOD_TICKS;
        loadConfig();
        saveAllPlayers();
        // Reload all online player objects
        this.users.values().forEach(OnlinePlayer::reload);
    }

    /** Saves on the calling thread. Queued saves must have finished first, or an older one could win. */
    @Override
    public void unload() {
        if (this.saveTask != null) {
            this.saveTask.cancel();
            this.saveTask = null;
        }
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
            blockSaveAllPlayers();
        }
    }

    public void savePlayer(@NotNull OnlinePlayer player) {
        String playerName = player.getPlayer().getName();
        PlayerData copy = new PlayerData(player.getPlayerData());
        logFailure(CompletableFuture.runAsync(() -> this.databaseAdapter.savePlayerData(copy), this.databaseExecutor),
                "Failed to save player data for player: " + playerName);
    }

    public void removePlayer(@NotNull UUID player) {
        logFailure(CompletableFuture.runAsync(() -> this.databaseAdapter.removePlayerData(player), this.databaseExecutor),
                "Failed to remove player data for " + player);
    }

    public void removeOnlinePlayer(@NotNull Player player, boolean save) {
        OnlinePlayer onlinePlayer = this.users.get(player.getUniqueId());
        if (save) {
            savePlayer(onlinePlayer);
        }
        onlinePlayer.removeEffects();
        this.users.remove(player.getUniqueId());
    }

    /** @return session or null while async join load is in progress (not the same as Cloud rejecting an invalid player name). */
    @Nullable
    public OnlinePlayer getOnlinePlayer(@NotNull Player player) {
        return this.users.get(player.getUniqueId());
    }

    @NotNull
    public Optional<OnlinePlayer> getOnlinePlayer(@NotNull String name) {
        Player player = this.plugin.getServer().getPlayerExact(name);
        if (player == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.users.get(player.getUniqueId()));
    }

    /**
     * Loads a player's records and starts their session.
     *
     * @return fails when the records could not be read or the player left meanwhile. No session is
     *         created then: an empty one would later be saved over the player's real records.
     */
    @NotNull
    public CompletableFuture<OnlinePlayer> getOrLoadUser(@NotNull UUID playerUuid, boolean forceLoad) {
        OnlinePlayer existingPlayer = this.users.get(playerUuid);
        if (existingPlayer != null && !forceLoad) {
            return CompletableFuture.completedFuture(existingPlayer);
        }
        CompletableFuture<OnlinePlayer> future = new CompletableFuture<>();
        CompletableFuture<PlayerData> load =
                CompletableFuture.supplyAsync(() -> this.databaseAdapter.getPlayerData(playerUuid), this.databaseExecutor);
        logFailure(load, "Failed to load player data for " + playerUuid
                + "; they have no Health session until they rejoin");
        load.thenAcceptAsync(playerData -> startSession(playerData, future), this.mainThreadExecutor)
                .exceptionally(exception -> {
                    future.completeExceptionally(exception);
                    return null;
                });
        return future;
    }

    private void startSession(@NotNull PlayerData playerData, @NotNull CompletableFuture<OnlinePlayer> future) {
        OnlinePlayer onlinePlayer;
        try {
            // Throws when the player left while their records were loading.
            onlinePlayer = this.playerFactory.createOnlinePlayer(playerData);
        } catch (IllegalArgumentException ex) {
            future.completeExceptionally(ex);
            return;
        }
        this.users.put(playerData.uuid(), onlinePlayer);
        future.complete(onlinePlayer);
    }

    @NotNull
    public Collection<OnlinePlayer> onlinePlayers() {
        return List.copyOf(this.users.values());
    }

    public double getDefaultTemp() {
        return this.defaultTemp;
    }
}

