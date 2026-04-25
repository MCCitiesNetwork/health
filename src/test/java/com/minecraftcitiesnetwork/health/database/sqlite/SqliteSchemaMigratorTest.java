package com.minecraftcitiesnetwork.health.database.sqlite;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

class SqliteSchemaMigratorTest {

    private static final Logger LOGGER = Logger.getLogger(SqliteSchemaMigratorTest.class.getName());
    private static final Path MIGRATIONS_DIR = Path.of("sql/migrations");

    @TempDir
    Path dir;

    @Test
    void rejectsDatabaseWithVersionNewerThanSupported() throws Exception {
        String jdbcUrl = jdbcUrl("newer-db.sqlite");

        SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR,
                SqliteSchemaMigrator.defaultMigrations(), LOGGER);

        writeFutureSchemaVersion(jdbcUrl, 99, "from-the-future");

        SQLException ex = Assertions.assertThrows(SQLException.class, () ->
                SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR,
                        SqliteSchemaMigrator.defaultMigrations(), LOGGER));
        Assertions.assertTrue(
                ex.getMessage().contains("newer"),
                "expected message to mention 'newer', was: " + ex.getMessage());
    }

    @Test
    void exactMaxVersionIsAccepted() throws Exception {
        String jdbcUrl = jdbcUrl("equal-db.sqlite");

        SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR,
                SqliteSchemaMigrator.defaultMigrations(), LOGGER);
        // Re-running with the same migration list must be a no-op, not a downgrade.
        Assertions.assertDoesNotThrow(() ->
                SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR,
                        SqliteSchemaMigrator.defaultMigrations(), LOGGER));
    }

    private String jdbcUrl(String fileName) {
        return "jdbc:sqlite:" + dir.resolve(fileName).toAbsolutePath();
    }

    private static void writeFutureSchemaVersion(String jdbcUrl, int version, String description) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "INSERT INTO schema_version(version, description) VALUES ("
                            + version + ", '" + description + "')");
        }
    }
}
