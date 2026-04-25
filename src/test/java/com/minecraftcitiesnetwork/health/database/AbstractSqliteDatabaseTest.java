package com.minecraftcitiesnetwork.health.database;

import org.junit.jupiter.api.BeforeEach;

import java.nio.file.Path;
import java.sql.SQLException;

/** Base for SQLite adapter tests: {@code @BeforeAll} calls {@link #prepareDatabase}, {@code @BeforeEach} clears rows. */
abstract class AbstractSqliteDatabaseTest {

    protected static Path dbFile;

    protected static void prepareDatabase(Path dir, String sqliteFileName) throws SQLException {
        dbFile = dir.resolve(sqliteFileName);
        SqliteSharedDatabaseSupport.createSchema(dbFile);
    }

    @BeforeEach
    void clearSqliteTables() throws SQLException {
        SqliteSharedDatabaseSupport.clearAllData(dbFile);
    }
}
