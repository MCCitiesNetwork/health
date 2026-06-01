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
import com.minecraftcitiesnetwork.health.utils.ExecutorUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager implements IManager {

    private static final long SAVE_PERIOD_TICKS = Tick.tick()
            .fromDuration(Duration.of(600, ChronoUnit.SECONDS));

    private long saveIntervalTicks;
    private final Plugin plugin;
    private PlayerFactory playerFactory;
    private final ExecutorUtil executorUtil;
    private final PlayerDatabaseAdapter databaseAdapter;
    private final PluginConfiguration pluginConfiguration;
    private final TemperatureModifiers temperatureModifiers;
    private final EssentialsManager essentialsManager;
    private final Map<UUID, OnlinePlayer> users = new ConcurrentHashMap<>();
    private double defaultTemp;
    private BukkitTask updateTask;
    private BukkitTask saveTask;

    public PlayerManager(
            @Nonnull Plugin plugin,
            @Nonnull ExecutorUtil executorUtil,
            @Nonnull PlayerDatabaseAdapter databaseAdapter,
            @Nonnull PluginConfiguration pluginConfiguration,
            @Nonnull TemperatureModifiers temperatureModifiers,
            @Nonnull EssentialsManager essentialsManager
    ) {
        this.plugin = plugin;
        this.executorUtil = executorUtil;
        this.playerFactory = new NoOpPlayerFactory();
        this.databaseAdapter = databaseAdapter;
        this.pluginConfiguration = pluginConfiguration;
        this.temperatureModifiers = temperatureModifiers;
        this.essentialsManager = essentialsManager;
    }

    public boolean isAfk(@Nonnull Player player) {
        return this.essentialsManager.isAfk(player);
    }

    @Nonnull
    public PluginConfiguration pluginConfiguration() {
        return this.pluginConfiguration;
    }

    @Nonnull
    public List<TempModifier> temperatureModifiers() {
        return this.temperatureModifiers.modifiers();
    }

    public void setPlayerFactory(@Nonnull PlayerFactory playerFactory) {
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
        this.executorUtil.runAsync(() -> this.databaseAdapter.savePlayerData(copy));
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

    @Override
    public void unload() {
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
            blockSaveAllPlayers();
        }
    }

    public void savePlayer(@Nonnull OnlinePlayer player) {
        String playerName = player.getPlayer().getName();
        PlayerData copy = new PlayerData(player.getPlayerData());
        this.executorUtil.runAsync(() -> this.databaseAdapter.savePlayerData(copy))
                .whenComplete((unused, exception) -> {
                    if (exception != null) {
                        this.plugin.getLogger()
                                .severe(() -> "Failed to save player data for player: " + playerName);
                        exception.printStackTrace();
                    }
                });
    }

    public void removePlayer(@Nonnull UUID player) {
        this.executorUtil.runAsync(() -> this.databaseAdapter.removePlayerData(player));
    }

    public void removeOnlinePlayer(@Nonnull Player player, boolean save) {
        OnlinePlayer onlinePlayer = this.users.get(player.getUniqueId());
        if (save) {
            savePlayer(onlinePlayer);
        }
        onlinePlayer.removeEffects();
        this.users.remove(player.getUniqueId());
    }

    /** @return session or null while async join load is in progress (not the same as Cloud rejecting an invalid player name). */
    @Nullable
    public OnlinePlayer getOnlinePlayer(@Nonnull Player player) {
        return this.users.get(player.getUniqueId());
    }

    @Nonnull
    public Optional<OnlinePlayer> getOnlinePlayer(@Nonnull String name) {
        Player player = this.plugin.getServer().getPlayerExact(name);
        if (player == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.users.get(player.getUniqueId()));
    }

    @Nonnull
    public OnlinePlayer getOrCreateOnlinePlayer(@Nonnull UUID playerUuid) {
        return this.users.computeIfAbsent(playerUuid, this::createOnlinePlayer);
    }

    @Nonnull
    private OnlinePlayer createOnlinePlayer(@Nonnull UUID playerUuid) {
        return this.playerFactory.createOnlinePlayer(new PlayerData(playerUuid));
    }

    public CompletableFuture<OnlinePlayer> getOrLoadUser(@Nonnull UUID playerUuid, boolean forceLoad) {
        OnlinePlayer existingPlayer = this.users.get(playerUuid);
        if (existingPlayer != null && !forceLoad) {
            return CompletableFuture.completedFuture(existingPlayer);
        }
        CompletableFuture<OnlinePlayer> future = new CompletableFuture<>();
        this.executorUtil.runAsync(() -> this.databaseAdapter.getPlayerData(playerUuid)).exceptionally(exception -> {
            if (exception != null) {
                this.plugin.getLogger().severe(() -> "Failed to load player data for user: " + playerUuid);
                exception.printStackTrace();
            }
            return null;
        }).thenAccept(playerData -> this.executorUtil.runSync(() -> {
            OnlinePlayer onlinePlayer;
            if (playerData == null) {
                onlinePlayer = createOnlinePlayer(playerUuid);
            } else {
                onlinePlayer = this.playerFactory.createOnlinePlayer(playerData);
            }
            this.users.put(playerUuid, onlinePlayer);
            future.complete(onlinePlayer);
        }));
        return future;
    }

    @Nonnull
    public Collection<OnlinePlayer> onlinePlayers() {
        return List.copyOf(this.users.values());
    }

    public double getDefaultTemp() {
        return this.defaultTemp;
    }
}

