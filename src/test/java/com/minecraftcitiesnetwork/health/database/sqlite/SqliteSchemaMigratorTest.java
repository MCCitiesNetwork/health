package com.minecraftcitiesnetwork.health.database.sqlite;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.function.UnaryOperator;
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

    @Test
    void aVersionTwoDatabaseKeepsEveryRowUnderTheNewNames() throws Exception {
        String jdbcUrl = versionTwoDatabase("database.db");

        migrateAll(jdbcUrl);

        Assertions.assertEquals("flu|cough", select(jdbcUrl, "SELECT diseaseId || '|' || symptomId FROM PlayerDisease"));
        Assertions.assertEquals("syrup|rash", select(jdbcUrl, "SELECT treatmentId || '|' || symptomId FROM PlayerTreatment"));
        Assertions.assertEquals("syrup|30", select(jdbcUrl, "SELECT treatmentId || '|' || internalAmount FROM PlayerBloodstream"));
        Assertions.assertEquals("7|jab|2030-01-01T00:00:00Z", select(jdbcUrl, """
                SELECT vaccinationRecordId || '|' || vaccineId || '|' || vaccineExpiryDate FROM VaccinationRecord
                """));
        Assertions.assertEquals("1|2|3", select(jdbcUrl,
                "SELECT blockPosX || '|' || blockPosY || '|' || blockPosZ FROM BlockPosition"));
        Assertions.assertEquals("3", select(jdbcUrl, "SELECT MAX(version) FROM health_schema_version"));
        Assertions.assertEquals("0", select(jdbcUrl, "SELECT COUNT(*) FROM pragma_foreign_key_check"));
    }

    @Test
    void onlyTheUpgradeFromFourIsReported() throws Exception {
        String upgraded = versionTwoDatabase("database.db");

        Assertions.assertTrue(migrateAll(upgraded));
        Assertions.assertFalse(migrateAll(upgraded));
        Assertions.assertFalse(migrateAll(jdbcUrl("new.db")));
    }

    @Test
    void theNewTableNamesArePascalCase() throws Exception {
        String jdbcUrl = jdbcUrl("database.db");

        migrateAll(jdbcUrl);

        Assertions.assertEquals("BlockPosition,Disease,PlayerBloodstream,PlayerDisease,PlayerTreatment,Symptom,"
                + "Treatment,VaccinationRecord,Vaccine,health_schema_version", select(jdbcUrl, """
                SELECT group_concat(name, ',') FROM
                (SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name)
                """));
    }

    @Test
    void deletingAModelStillCascadesAfterTheRename() throws Exception {
        String jdbcUrl = versionTwoDatabase("database.db");
        migrateAll(jdbcUrl);

        execute(jdbcUrl, "PRAGMA foreign_keys = ON", "DELETE FROM Disease", "DELETE FROM Vaccine", "DELETE FROM Treatment");

        Assertions.assertEquals("0", select(jdbcUrl, """
                SELECT (SELECT COUNT(*) FROM PlayerDisease) + (SELECT COUNT(*) FROM VaccinationRecord)
                     + (SELECT COUNT(*) FROM PlayerTreatment) + (SELECT COUNT(*) FROM PlayerBloodstream)
                """));
    }

    @Test
    void theOldDatabaseIsCopiedBeforeTheRename() throws Exception {
        String jdbcUrl = versionTwoDatabase("database.db");

        migrateAll(jdbcUrl);

        String copy = jdbcUrl("database-pre-v3.db");
        Assertions.assertEquals("flu", select(copy, "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
        Assertions.assertEquals("2", select(copy, "SELECT MAX(version) FROM schema_version"));
    }

    @Test
    void anEarlierCopyIsKeptAndANewOneWrittenBesideIt() throws Exception {
        String jdbcUrl = versionTwoDatabase("database.db");
        Files.writeString(this.dir.resolve("database-pre-v3.db"), "an earlier copy");

        migrateAll(jdbcUrl);

        Assertions.assertEquals("an earlier copy", Files.readString(this.dir.resolve("database-pre-v3.db")));
        Assertions.assertEquals("flu", select(jdbcUrl("database-pre-v3-2.db"),
                "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
    }

    @Test
    void aNewDatabaseAndAMigratedOneAreNotCopied() throws Exception {
        String jdbcUrl = jdbcUrl("database.db");

        migrateAll(jdbcUrl);
        migrateAll(jdbcUrl);

        Assertions.assertFalse(Files.exists(this.dir.resolve("database-pre-v3.db")));
    }

    @Test
    void aFailedCopyLeavesTheDatabaseUntouched() throws Exception {
        String jdbcUrl = versionTwoDatabase("database.db");
        UnaryOperator<Path> unwritable = database -> this.dir.resolve("no-such-folder/copy.db");

        Assertions.assertThrows(SQLException.class, () -> SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR,
                SqliteSchemaMigrator.defaultMigrations(), LOGGER, unwritable));

        Assertions.assertEquals("2", select(jdbcUrl, "SELECT MAX(version) FROM schema_version"));
        Assertions.assertEquals("flu", select(jdbcUrl, "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
    }

    private static boolean migrateAll(String jdbcUrl) throws Exception {
        return SqliteSchemaMigrator.migrate(jdbcUrl, MIGRATIONS_DIR, SqliteSchemaMigrator.defaultMigrations(), LOGGER);
    }

    /** A database as 4.x left it: the shipped V1 and V2 scripts, the old version table and one row everywhere. */
    private String versionTwoDatabase(String fileName) throws Exception {
        String jdbcUrl = jdbcUrl(fileName);
        for (String script : new String[]{"V1__initial_schema.sql", "V2__player_bloodstream.sql"}) {
            try (InputStream sql = getClass().getResourceAsStream("/sql/migrations/" + script)) {
                execute(jdbcUrl, new String(sql.readAllBytes(), StandardCharsets.UTF_8).split(";"));
            }
        }
        execute(jdbcUrl,
                "CREATE TABLE schema_version (version INTEGER NOT NULL PRIMARY KEY, description TEXT NOT NULL,"
                        + " applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)",
                "INSERT INTO schema_version(version, description) VALUES (1, 'a'), (2, 'b')",
                "INSERT INTO DISEASE VALUES ('flu')", "INSERT INTO SYMPTOM VALUES ('cough'), ('rash')",
                "INSERT INTO TREATMENT VALUES ('syrup')", "INSERT INTO VACCINE VALUES ('jab')",
                "INSERT INTO PLAYER_DISEASE_LOOKUP VALUES (x'01', 'flu', 'cough')",
                "INSERT INTO PLAYER_TREATMENT_LOOKUP VALUES (x'01', 'syrup', 'rash')",
                "INSERT INTO PLAYER_BLOODSTREAM VALUES (x'01', 'syrup', 30)",
                "INSERT INTO VACCINATION_RECORD VALUES (7, x'01', 'jab', '2030-01-01T00:00:00Z')",
                "INSERT INTO BLOCK_POSITION VALUES (x'02', 1, 2, 3)");
        return jdbcUrl;
    }

    private static void execute(String jdbcUrl, String... statements) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static String select(String jdbcUrl, String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            return rows.next() ? rows.getString(1) : null;
        }
    }

    private String jdbcUrl(String fileName) {
        return "jdbc:sqlite:" + dir.resolve(fileName).toAbsolutePath();
    }

    private static void writeFutureSchemaVersion(String jdbcUrl, int version, String description) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "INSERT INTO health_schema_version(version, description) VALUES ("
                            + version + ", '" + description + "')");
        }
    }
}
