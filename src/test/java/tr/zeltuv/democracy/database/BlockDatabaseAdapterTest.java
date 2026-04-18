package tr.zeltuv.democracy.database;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
    void roundTripInsertQueryAndRemove() throws SQLException {
        UUID world = UUID.randomUUID();

        try (BlockDatabaseAdapter adapter = new BlockDatabaseAdapter()) {
            adapter.init(dbFile.toAbsolutePath().toString());

            var a = new DatabaseBlockPosition(world, 1, 2, 3);
            var b = new DatabaseBlockPosition(world, 4, 5, 6);
            adapter.insertBlockPositions(List.of(a, b));

            List<DatabaseBlockPosition> loaded = adapter.getAllPositions(world);
            Assertions.assertEquals(2, loaded.size());
            Assertions.assertTrue(loaded.contains(a));
            Assertions.assertTrue(loaded.contains(b));

            adapter.removeBlockPositions(List.of(a));
            loaded = adapter.getAllPositions(world);
            Assertions.assertEquals(1, loaded.size());
            Assertions.assertEquals(b, loaded.getFirst());
        }
    }
}
