package com.minecraftcitiesnetwork.health.database.sqlite;

import com.minecraftcitiesnetwork.health.database.TestDatabases;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

    @TempDir
    Path dir;

    @Test
    void rejectsDatabaseWithVersionNewerThanSupported() throws Exception {
        Path file = this.dir.resolve("newer-db.sqlite");

        migrateAll(file);

        TestDatabases.execute(file,
                "INSERT INTO health_schema_version(version, description) VALUES (99, 'from-the-future')");

        SQLException ex = Assertions.assertThrows(SQLException.class, () -> migrateAll(file));
        Assertions.assertTrue(
                ex.getMessage().contains("newer"),
                "expected message to mention 'newer', was: " + ex.getMessage());
    }

    @Test
    void aVersionTwoDatabaseKeepsEveryRowUnderTheNewNames() throws Exception {
        Path file = versionTwoDatabase("database.db");

        migrateAll(file);

        Assertions.assertEquals("flu|cough,flu|rash", select(file,
                "SELECT group_concat(diseaseId || '|' || symptomId) FROM PlayerDiseaseSymptom"));
        Assertions.assertEquals("01|flu", select(file,
                "SELECT group_concat(hex(playerUuid) || '|' || diseaseId) FROM PlayerDisease"));
        Assertions.assertEquals("syrup|rash", select(file, "SELECT treatmentId || '|' || symptomId FROM PlayerTreatment"));
        Assertions.assertEquals("syrup|30", select(file, "SELECT treatmentId || '|' || internalAmount FROM PlayerBloodstream"));
        Assertions.assertEquals("7|jab|2030-01-01T00:00:00Z", select(file, """
                SELECT vaccinationRecordId || '|' || vaccineId || '|' || vaccineExpiryDate FROM VaccinationRecord
                """));
        Assertions.assertEquals("1|2|3", select(file,
                "SELECT blockPosX || '|' || blockPosY || '|' || blockPosZ FROM BlockPosition"));
        Assertions.assertEquals("4", select(file, "SELECT MAX(version) FROM health_schema_version"));
        Assertions.assertEquals("0", select(file, "SELECT COUNT(*) FROM pragma_foreign_key_check"));
    }

    @Test
    void onlyTheUpgradeFromFourIsReported() throws Exception {
        Path upgraded = versionTwoDatabase("database.db");

        Assertions.assertTrue(migrateAll(upgraded));
        Assertions.assertFalse(migrateAll(upgraded));
        Assertions.assertFalse(migrateAll(this.dir.resolve("new.db")));
    }

    @Test
    void theNewTableNamesArePascalCase() throws Exception {
        Path file = this.dir.resolve("database.db");

        migrateAll(file);

        Assertions.assertEquals("BlockPosition,Disease,PlayerBloodstream,PlayerDisease,PlayerDiseaseSymptom,PlayerTreatment,Symptom,"
                + "Treatment,VaccinationRecord,Vaccine,health_schema_version", select(file, """
                SELECT group_concat(name, ',') FROM
                (SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name)
                """));
    }

    @Test
    void deletingAModelStillCascadesAfterTheRename() throws Exception {
        Path file = versionTwoDatabase("database.db");
        migrateAll(file);

        TestDatabases.execute(file, "PRAGMA foreign_keys = ON", "DELETE FROM Disease", "DELETE FROM Vaccine", "DELETE FROM Treatment");

        Assertions.assertEquals("0", select(file, """
                SELECT (SELECT COUNT(*) FROM PlayerDisease) + (SELECT COUNT(*) FROM VaccinationRecord)
                     + (SELECT COUNT(*) FROM PlayerDiseaseSymptom)
                     + (SELECT COUNT(*) FROM PlayerTreatment) + (SELECT COUNT(*) FROM PlayerBloodstream)
                """));
    }

    @Test
    void theOldDatabaseIsCopiedBeforeTheRename() throws Exception {
        Path file = versionTwoDatabase("database.db");

        migrateAll(file);

        Path copy = this.dir.resolve("database-pre-v4.db");
        Assertions.assertEquals("flu", select(copy, "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
        Assertions.assertEquals("2", select(copy, "SELECT MAX(version) FROM schema_version"));
    }

    @Test
    void anEarlierCopyIsKeptAndANewOneWrittenBesideIt() throws Exception {
        Path file = versionTwoDatabase("database.db");
        Files.writeString(this.dir.resolve("database-pre-v4.db"), "an earlier copy");

        migrateAll(file);

        Assertions.assertEquals("an earlier copy", Files.readString(this.dir.resolve("database-pre-v4.db")));
        Assertions.assertEquals("flu", select(this.dir.resolve("database-pre-v4-2.db"),
                "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
    }

    @Test
    void aNewDatabaseAndAMigratedOneAreNotCopied() throws Exception {
        Path file = this.dir.resolve("database.db");

        migrateAll(file);
        migrateAll(file);

        Assertions.assertFalse(Files.exists(this.dir.resolve("database-pre-v4.db")));
    }

    @Test
    void aFailedCopyLeavesTheDatabaseUntouched() throws Exception {
        Path file = versionTwoDatabase("database.db");
        UnaryOperator<Path> unwritable = database -> this.dir.resolve("no-such-folder/copy.db");

        Assertions.assertThrows(SQLException.class, () -> SqliteSchemaMigrator.migrate(file, LOGGER, unwritable));

        Assertions.assertEquals("2", select(file, "SELECT MAX(version) FROM schema_version"));
        Assertions.assertEquals("flu", select(file, "SELECT disease_id FROM PLAYER_DISEASE_LOOKUP"));
    }

    private static boolean migrateAll(Path file) throws Exception {
        return SqliteSchemaMigrator.migrate(file, LOGGER);
    }

    /** A database as 4.x left it: the shipped V1 and V2 scripts, the old version table and one row everywhere. */
    private Path versionTwoDatabase(String fileName) throws Exception {
        Path file = this.dir.resolve(fileName);
        for (String script : new String[]{"V1__initial_schema.sql", "V2__player_bloodstream.sql"}) {
            TestDatabases.execute(file,
                    Files.readString(Path.of("src/main/resources/sql/migrations", script)).split(";"));
        }
        TestDatabases.execute(file,
                "CREATE TABLE schema_version (version INTEGER NOT NULL PRIMARY KEY, description TEXT NOT NULL,"
                        + " applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)",
                "INSERT INTO schema_version(version, description) VALUES (1, 'a'), (2, 'b')",
                "INSERT INTO DISEASE VALUES ('flu')", "INSERT INTO SYMPTOM VALUES ('cough'), ('rash')",
                "INSERT INTO TREATMENT VALUES ('syrup')", "INSERT INTO VACCINE VALUES ('jab')",
                "INSERT INTO PLAYER_DISEASE_LOOKUP VALUES (x'01', 'flu', 'cough'), (x'01', 'flu', 'rash')",
                "INSERT INTO PLAYER_TREATMENT_LOOKUP VALUES (x'01', 'syrup', 'rash')",
                "INSERT INTO PLAYER_BLOODSTREAM VALUES (x'01', 'syrup', 30)",
                "INSERT INTO VACCINATION_RECORD VALUES (7, x'01', 'jab', '2030-01-01T00:00:00Z')",
                "INSERT INTO BLOCK_POSITION VALUES (x'02', 1, 2, 3)");
        return file;
    }

    private static String select(Path file, String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(SqliteDatabase.jdbcUrl(file));
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            return rows.next() ? rows.getString(1) : null;
        }
    }
}
