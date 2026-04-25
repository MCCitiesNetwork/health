package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.entity.BlockPositionEntity;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

class SqliteBlockPositionMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectByWorldReturnsOnlyThatWorldsRows() {
        UUID worldA = UUID.randomUUID();
        UUID worldB = UUID.randomUUID();
        BlockPositionEntity a1 = new BlockPositionEntity(worldA, 1, 2, 3);
        BlockPositionEntity a2 = new BlockPositionEntity(worldA, 4, 5, 6);
        BlockPositionEntity b1 = new BlockPositionEntity(worldB, 7, 8, 9);

        inSession(w -> {
            w.blockPositionMapper().insert(a1);
            w.blockPositionMapper().insert(a2);
            w.blockPositionMapper().insert(b1);
        });

        List<BlockPositionEntity> loaded = inSessionReturning(w -> w.blockPositionMapper().selectByWorld(worldA));
        Assertions.assertEquals(2, loaded.size());
        Assertions.assertTrue(loaded.contains(a1));
        Assertions.assertTrue(loaded.contains(a2));
    }

    @Test
    void insertIsIdempotentOnPrimaryKeyCollision() {
        UUID world = UUID.randomUUID();
        BlockPositionEntity row = new BlockPositionEntity(world, 1, 2, 3);

        inSession(w -> {
            w.blockPositionMapper().insert(row);
            w.blockPositionMapper().insert(row);
        });

        List<BlockPositionEntity> loaded = inSessionReturning(w -> w.blockPositionMapper().selectByWorld(world));
        Assertions.assertEquals(1, loaded.size());
    }

    @Test
    void deleteRemovesMatchingRowOnly() {
        UUID world = UUID.randomUUID();
        BlockPositionEntity keep = new BlockPositionEntity(world, 1, 2, 3);
        BlockPositionEntity remove = new BlockPositionEntity(world, 4, 5, 6);

        inSession(w -> {
            w.blockPositionMapper().insert(keep);
            w.blockPositionMapper().insert(remove);
        });
        inSession(w -> w.blockPositionMapper().delete(remove));

        List<BlockPositionEntity> loaded = inSessionReturning(w -> w.blockPositionMapper().selectByWorld(world));
        Assertions.assertEquals(List.of(keep), loaded);
    }
}
