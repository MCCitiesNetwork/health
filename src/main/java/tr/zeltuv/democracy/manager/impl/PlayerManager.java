/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.manager.impl;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.Settings;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.database.PlayerData;
import tr.zeltuv.democracy.database.PlayerDatabaseAdapter;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.player.NoOpPlayerFactory;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.player.PlayerFactory;
import tr.zeltuv.democracy.utils.ExecutorUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.sql.SQLException;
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

    private long saveIntervalTicks;
    private final Plugin plugin;
    private PlayerFactory playerFactory;
    private final ExecutorUtil executorUtil;
    private final PlayerDatabaseAdapter databaseAdapter;
    private final Map<UUID, OnlinePlayer> users = new ConcurrentHashMap<>();
    private double defaultTemp;
    private BukkitTask updateTask;
    private BukkitTask saveTask;

    public PlayerManager(
            @Nonnull Plugin plugin,
            @Nonnull ExecutorUtil executorUtil,
            @Nonnull PlayerDatabaseAdapter databaseAdapter
    ) {
        this.plugin = plugin;
        this.executorUtil = executorUtil;
        this.playerFactory = new NoOpPlayerFactory();
        this.databaseAdapter = databaseAdapter;
    }

    public void setPlayerFactory(@Nonnull PlayerFactory playerFactory) {
        this.playerFactory = Objects.requireNonNull(playerFactory);
    }

    @Override
    public void load(Plugin plugin, Settings settings) {
        this.saveIntervalTicks = settings.savePeriodTicks();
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
        try {
            this.databaseAdapter.savePlayerData(playerData);
        } catch (SQLException ex) {
            this.plugin.getLogger().severe("Failed to save player data!");
            ex.printStackTrace();
        }
    }

    public void loadConfig() {
        this.defaultTemp = Configuration.CONFIGURATION.getDouble("default-temp");
    }

    @Override
    public void reload(@NotNull Plugin plugin, Settings settings) {
        this.saveIntervalTicks = settings.savePeriodTicks();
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

    public void savePlayer(@Nonnull Player player) {
        OnlinePlayer onlinePlayer = getOnlinePlayer(player);
        if (onlinePlayer != null) {
            PlayerData copy = new PlayerData(onlinePlayer.getPlayerData());
            this.executorUtil.runAsync(() -> this.databaseAdapter.savePlayerData(copy))
                    .whenComplete((unused, exception) -> {
                        if (exception != null) {
                            this.plugin.getLogger()
                                    .severe(() -> "Failed to save player data for player: " + player.getName());
                            exception.printStackTrace();
                        }
                    });
        } else {
            this.executorUtil.runAsync(() -> this.databaseAdapter.removePlayerData(player.getUniqueId()));
        }
    }

    public void removeOnlinePlayer(@Nonnull Player player, boolean save) {
        OnlinePlayer onlinePlayer = this.users.get(player.getUniqueId());
        onlinePlayer.removeTransientEffects();
        if (save) {
            savePlayer(player);
        }
        this.users.remove(player.getUniqueId());
    }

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
        return Optional.of(this.users.get(player.getUniqueId()));
    }

    @Nonnull
    public OnlinePlayer getOrCreateOnlinePlayer(@Nonnull UUID playerUuid) {
        return this.users.computeIfAbsent(playerUuid, this::createOnlinePlayer);
    }

    @Nonnull
    private OnlinePlayer createOnlinePlayer(@Nonnull UUID playerUuid) {
        return this.playerFactory.createOnlinePlayer(new PlayerData(playerUuid,
                Collections.emptySet(),
                Collections.emptySet()));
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

