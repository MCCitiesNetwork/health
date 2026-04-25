package com.minecraftcitiesnetwork.health.basin;

import net.kyori.adventure.key.Key;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class WashBasinController {

    public static final TypedKey<Instant> WASH_BASIN_LAST_INTERACTION = new TypedKey<>(Instant.class,
            Key.key("health:wash-basin-last-interaction"));

    private final Plugin plugin;
    private final BukkitScheduler scheduler;
    private final BlockDatabaseAdapter databaseAdapter;
    private final Map<UUID, Set<DatabaseBlockPosition>> positions = new HashMap<>();


    public WashBasinController(@Nonnull Plugin plugin, @Nonnull BlockDatabaseAdapter blockDatabaseAdapter) {
        this.plugin = plugin;
        this.scheduler = plugin.getServer().getScheduler();
        this.databaseAdapter = blockDatabaseAdapter;
    }

    public void reload() {
        this.positions.clear();
        loadFromDatabaseAsync();
    }

    public void loadFromDatabase() {
        Map<UUID, Set<DatabaseBlockPosition>> globalPositions = new HashMap<>();
        for (World world : this.plugin.getServer().getWorlds()) {
            List<DatabaseBlockPosition> positionList;
            try {
                positionList = this.databaseAdapter.getAllPositions(world.getUID());
            } catch (RuntimeException ex) {
                this.plugin.getLogger().warning("Failed to retrieve block positions for world: " + world.getName());
                ex.printStackTrace();
                continue;
            }
            globalPositions.put(world.getUID(), new HashSet<>(positionList));
        }
        this.positions.clear();
        this.positions.putAll(globalPositions);

    }

    public void loadFromDatabaseAsync() {
        List<UUID> worlds = this.plugin.getServer().getWorlds().stream().map(World::getUID).toList();
        this.scheduler.runTaskAsynchronously(this.plugin, () -> {
            Map<UUID, Set<DatabaseBlockPosition>> globalPositions = new HashMap<>();
            for (UUID world : worlds) {
                List<DatabaseBlockPosition> positionList;
                try {
                    positionList = this.databaseAdapter.getAllPositions(world);
                } catch (RuntimeException ex) {
                    this.plugin.getLogger().warning("Failed to retrieve block positions for world: " + world);
                    ex.printStackTrace();
                    continue;
                }
                globalPositions.put(world, new HashSet<>(positionList));
            }
            this.scheduler.runTask(this.plugin, () -> {
                this.positions.clear();
                this.positions.putAll(globalPositions);
            });
        });
    }

    public boolean isWashBasin(@Nonnull Location location) {
        Objects.requireNonNull(location.getWorld(), "location cannot have a null world!");
        Set<DatabaseBlockPosition> blockPositions = this.positions.getOrDefault(location.getWorld().getUID(), Collections.emptySet());

        return blockPositions.contains(DatabaseBlockPosition.of(location));
    }

    public void addPositionAsync(@Nonnull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        Set<DatabaseBlockPosition> positionsForWorld = this.positions.computeIfAbsent(position.worldUID(), $ -> new HashSet<>());
        // Already exists
        if (!positionsForWorld.add(position)) {
            return;
        }
        this.scheduler.runTaskAsynchronously(this.plugin, () -> {
            try {
                this.databaseAdapter.insertBlockPositions(Collections.singletonList(position));
            } catch (RuntimeException ex) {
                this.plugin.getLogger().warning("Failed to add block position: " + position);
                ex.printStackTrace();
            }
        });
    }

    public void removePositionAsync(@Nonnull Location location) {
        DatabaseBlockPosition position = DatabaseBlockPosition.of(location);
        Set<DatabaseBlockPosition> positionsForWorld = this.positions.get(position.worldUID());
        if (positionsForWorld == null || !positionsForWorld.remove(position)) {
            return;
        }
        this.scheduler.runTaskAsynchronously(this.plugin, () -> {
            try {
                this.databaseAdapter.removeBlockPositions(Collections.singletonList(position));
            } catch (RuntimeException ex) {
                this.plugin.getLogger().warning("Failed to add block position: " + position);
                ex.printStackTrace();
            }
        });
    }

}
