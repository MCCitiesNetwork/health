package com.minecraftcitiesnetwork.health.database;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

class BlockDatabaseAdapterTest extends AbstractSqliteDatabaseTest {

    @TempDir
    private static Path sharedDbDir;

    @BeforeAll
    static void initDatabaseFile() throws SQLException {
        prepareDatabase(sharedDbDir, "integration.sqlite");
    }

    @Test
    void roundTripInsertQueryAndRemove() {
        UUID world = UUID.randomUUID();

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            BlockDatabaseAdapter adapter = new BlockDatabaseAdapter(database);

            var firstPosition = new DatabaseBlockPosition(world, 1, 2, 3);
            var secondPosition = new DatabaseBlockPosition(world, 4, 5, 6);
            adapter.insertBlockPositions(List.of(firstPosition, secondPosition));

            List<DatabaseBlockPosition> loaded = adapter.getAllPositions(world);
            Assertions.assertEquals(2, loaded.size());
            Assertions.assertTrue(loaded.contains(firstPosition));
            Assertions.assertTrue(loaded.contains(secondPosition));

            adapter.removeBlockPositions(List.of(firstPosition));
            loaded = adapter.getAllPositions(world);
            Assertions.assertEquals(1, loaded.size());
            Assertions.assertEquals(secondPosition, loaded.getFirst());
        }
    }
}
