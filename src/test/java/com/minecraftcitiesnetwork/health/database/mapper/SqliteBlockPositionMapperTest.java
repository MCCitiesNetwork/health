package com.minecraftcitiesnetwork.health.database.mapper;

import com.minecraftcitiesnetwork.health.database.AbstractDatabaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;

import java.util.List;
import java.util.Set;
import java.util.UUID;

class SqliteBlockPositionMapperTest extends AbstractDatabaseTest {

    @Test
    void insertedPositionsOfEveryWorldAreRead() {
        UUID worldA = UUID.randomUUID();
        UUID worldB = UUID.randomUUID();
        DatabaseBlockPosition a1 = new DatabaseBlockPosition(worldA, 1, 2, 3);
        DatabaseBlockPosition a2 = new DatabaseBlockPosition(worldA, 4, 5, 6);
        DatabaseBlockPosition b1 = new DatabaseBlockPosition(worldB, 7, 8, 9);

        inSession(w -> {
            w.blockPositionMapper().insert(a1);
            w.blockPositionMapper().insert(a2);
            w.blockPositionMapper().insert(b1);
        });

        Assertions.assertEquals(Set.of(a1, a2, b1), Set.copyOf(positions()));
    }

    @Test
    void insertIsIdempotentOnPrimaryKeyCollision() {
        UUID world = UUID.randomUUID();
        DatabaseBlockPosition row = new DatabaseBlockPosition(world, 1, 2, 3);

        inSession(w -> {
            w.blockPositionMapper().insert(row);
            w.blockPositionMapper().insert(row);
        });

        Assertions.assertEquals(List.of(row), positions());
    }

    @Test
    void deleteRemovesMatchingRowOnly() {
        UUID world = UUID.randomUUID();
        DatabaseBlockPosition keep = new DatabaseBlockPosition(world, 1, 2, 3);
        DatabaseBlockPosition remove = new DatabaseBlockPosition(world, 4, 5, 6);

        inSession(w -> {
            w.blockPositionMapper().insert(keep);
            w.blockPositionMapper().insert(remove);
        });
        inSession(w -> w.blockPositionMapper().delete(remove));

        Assertions.assertEquals(List.of(keep), positions());
    }

    private List<DatabaseBlockPosition> positions() {
        return inSessionReturning(w -> w.blockPositionMapper().selectAll());
    }
}
