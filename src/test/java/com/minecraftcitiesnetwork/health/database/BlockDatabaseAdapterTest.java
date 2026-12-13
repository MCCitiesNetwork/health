package com.minecraftcitiesnetwork.health.database;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class BlockDatabaseAdapterTest extends AbstractDatabaseTest {

    @Test
    void roundTripInsertQueryAndRemove() {
        BlockDatabaseAdapter adapter = new BlockDatabaseAdapter(this.database);
        UUID world = UUID.randomUUID();
        DatabaseBlockPosition first = new DatabaseBlockPosition(world, 1, 2, 3);
        DatabaseBlockPosition second = new DatabaseBlockPosition(world, 4, 5, 6);

        adapter.insert(first);
        adapter.insert(second);
        Assertions.assertEquals(Set.of(first, second), Set.copyOf(adapter.getAllPositions()));

        adapter.delete(first);
        Assertions.assertEquals(List.of(second), adapter.getAllPositions());
    }
}
