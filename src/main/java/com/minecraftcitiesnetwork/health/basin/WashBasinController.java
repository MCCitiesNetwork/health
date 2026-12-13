package com.minecraftcitiesnetwork.health.basin;

import net.kyori.adventure.key.Key;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.logging.Level;

public class WashBasinController {

    public static final TypedKey<Instant> WASH_BASIN_LAST_INTERACTION = new TypedKey<>(Instant.class,
            Key.key("health:wash-basin-last-interaction"));

    private final Plugin plugin;
    private final Executor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final BlockDatabaseAdapter databaseAdapter;
    private final Map<UUID, Set<DatabaseBlockPosition>> positions = new HashMap<>();


    public WashBasinController(@NotNull Plugin plugin, @NotNull Executor databaseExecutor,
                               @NotNull Executor mainThreadExecutor,
                               @NotNull BlockDatabaseAdapter blockDatabaseAdapter) {
        this.plugin = plugin;
        this.databaseExecutor = databaseExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.databaseAdapter = blockDatabaseAdapter;
    }

    /** Re-reads every position. The known ones stay in force until the new ones have loaded. */
    public void reload() {
        List<UUID> worlds = worldIds();
        CompletableFuture.supplyAsync(() -> readPositions(worlds), this.databaseExecutor)
                .thenAcceptAsync(this::replacePositions, this.mainThreadExecutor)
                .exceptionally(exception -> {
                    this.plugin.getLogger().log(Level.WARNING,
                            "Failed to reload wash basins; keeping the known ones", exception);
                    return null;
                });
    }

    public void loadFromDatabase() {
        try {
            replacePositions(readPositions(worldIds()));
        } catch (RuntimeException ex) {
            this.plugin.getLogger().log(Level.SEVERE, "Failed to load wash basins", ex);
        }
    }

    @NotNull
    private List<UUID> worldIds() {
        return this.plugin.getServer().getWorlds().stream().map(World::getUID).toList();
    }

    @NotNull
    private Map<UUID, Set<DatabaseBlockPosition>> readPositions(@NotNull List<UUID> worlds) {
        Map<UUID, Set<DatabaseBlockPosition>> loaded = new HashMap<>();
        for (UUID world : worlds) {
            loaded.put(world, new HashSet<>(this.databaseAdapter.getAllPositions(world)));
        }
        return loaded;
    }

    private void replacePositions(@NotNull Map<UUID, Set<DatabaseBlockPosition>> loaded) {
        this.positions.clear();
        this.positions.putAll(loaded);
    }

    public boolean isWashBasin(@NotNull Location location) {
        Objects.requireNonNull(location.getWorld(), "location cannot have a null world!");
        Set<DatabaseBlockPosition> blockPositions = this.positions.getOrDefault(location.getWorld().getUID(), Collections.emptySet());

        return blockPositions.contains(DatabaseBlockPosition.of(location));
    }

    public void addPositionAsync(@NotNull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        Set<DatabaseBlockPosition> positionsForWorld = this.positions.computeIfAbsent(position.worldUID(), $ -> new HashSet<>());
        // Already exists
        if (!positionsForWorld.add(position)) {
            return;
        }
        logFailure(CompletableFuture.runAsync(
                () -> this.databaseAdapter.insertBlockPositions(Collections.singletonList(position)), this.databaseExecutor),
                "Failed to add block position: " + position);
    }

    public void removePositionAsync(@NotNull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        Set<DatabaseBlockPosition> positionsForWorld = this.positions.get(position.worldUID());
        if (positionsForWorld == null || !positionsForWorld.remove(position)) {
            return;
        }
        logFailure(CompletableFuture.runAsync(
                () -> this.databaseAdapter.removeBlockPositions(Collections.singletonList(position)), this.databaseExecutor),
                "Failed to remove block position: " + position);
    }

    private void logFailure(@NotNull CompletableFuture<Void> work, @NotNull String message) {
        work.exceptionally(exception -> {
            this.plugin.getLogger().log(Level.WARNING, message, exception);
            return null;
        });
    }
}
