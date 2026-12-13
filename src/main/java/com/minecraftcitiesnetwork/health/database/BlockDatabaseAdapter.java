package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BlockDatabaseAdapter {

    private final Database database;

    public BlockDatabaseAdapter(@NotNull Database database) {
        this.database = database;
    }

    @NotNull
    public List<DatabaseBlockPosition> getAllPositions() {
        try (SqlSessionWrapper session = this.database.openSession()) {
            return session.blockPositionMapper().selectAll();
        }
    }

    public void insert(@NotNull DatabaseBlockPosition position) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            session.blockPositionMapper().insert(position);
            session.commit();
        }
    }

    public void delete(@NotNull DatabaseBlockPosition position) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            session.blockPositionMapper().delete(position);
            session.commit();
        }
    }
}
