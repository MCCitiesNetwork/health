package com.minecraftcitiesnetwork.health.basin;

import com.minecraftcitiesnetwork.health.utils.Keys;
import org.bukkit.Location;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;

public class WashBasinController {

    public static final TypedKey<Instant> WASH_BASIN_LAST_INTERACTION =
            new TypedKey<>(Keys.create("wash-basin-last-interaction"));

    private final DatabaseExecutor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final BlockDatabaseAdapter databaseAdapter;
    private Set<DatabaseBlockPosition> positions = new HashSet<>();

    public WashBasinController(@NotNull DatabaseExecutor databaseExecutor,
                               @NotNull Executor mainThreadExecutor,
                               @NotNull BlockDatabaseAdapter blockDatabaseAdapter) {
        this.databaseExecutor = databaseExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.databaseAdapter = blockDatabaseAdapter;
    }

    /** Reads every stored position. The known ones stay in force until the new ones have loaded. */
    public void reload() {
        this.databaseExecutor.supply(this.databaseAdapter::getAllPositions,
                        "Failed to load wash basins; keeping the known ones")
                .thenAcceptAsync(loaded -> this.positions = new HashSet<>(loaded), this.mainThreadExecutor);
    }

    public boolean isWashBasin(@NotNull Location location) {
        return this.positions.contains(DatabaseBlockPosition.of(location));
    }

    public void addPositionAsync(@NotNull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        if (this.positions.add(position)) {
            this.databaseExecutor.run(() -> this.databaseAdapter.insert(position),
                    "Failed to add block position: " + position);
        }
    }

    public void removePositionAsync(@NotNull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        if (this.positions.remove(position)) {
            this.databaseExecutor.run(() -> this.databaseAdapter.delete(position),
                    "Failed to remove block position: " + position);
        }
    }
}
