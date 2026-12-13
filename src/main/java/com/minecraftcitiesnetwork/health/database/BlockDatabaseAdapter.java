package com.minecraftcitiesnetwork.health.database;

import org.apache.ibatis.session.SqlSession;
import com.minecraftcitiesnetwork.health.database.entity.BlockPositionEntity;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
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
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            List<BlockPositionEntity> rows = wrapper.blockPositionMapper().selectByWorld(world);
            List<DatabaseBlockPosition> result = new ArrayList<>(rows.size());
            for (BlockPositionEntity row : rows) {
                result.add(new DatabaseBlockPosition(row.worldId(), row.x(), row.y(), row.z()));
            }
            session.commit();
            return result;
        }
    }

    public void insertBlockPositions(@NotNull Collection<DatabaseBlockPosition> positions) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            BlockPositionMapper mapper = wrapper.blockPositionMapper();
            for (DatabaseBlockPosition pos : positions) {
                mapper.insert(new BlockPositionEntity(pos.worldUID(), pos.x(), pos.y(), pos.z()));
            }
            session.commit();
        }
    }

    public void removeBlockPositions(@NotNull Collection<DatabaseBlockPosition> positions) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            BlockPositionMapper mapper = wrapper.blockPositionMapper();
            for (DatabaseBlockPosition pos : positions) {
                mapper.delete(new BlockPositionEntity(pos.worldUID(), pos.x(), pos.y(), pos.z()));
            }
            session.commit();
        }
    }
}
