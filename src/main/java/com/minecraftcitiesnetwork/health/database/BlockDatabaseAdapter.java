package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class BlockDatabaseAdapter {

    private final Database database;

    public BlockDatabaseAdapter(@NotNull Database database) {
        this.database = database;
    }

    @NotNull
    public List<DatabaseBlockPosition> getAllPositions(@NotNull UUID world) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            return session.blockPositionMapper().selectByWorld(world);
        }
    }

    public void insertBlockPositions(@NotNull Collection<DatabaseBlockPosition> positions) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            positions.forEach(session.blockPositionMapper()::insert);
            session.commit();
        }
    }

    public void removeBlockPositions(@NotNull Collection<DatabaseBlockPosition> positions) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            positions.forEach(session.blockPositionMapper()::delete);
            session.commit();
        }
    }
}
