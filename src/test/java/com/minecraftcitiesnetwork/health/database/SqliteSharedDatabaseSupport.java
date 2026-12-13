package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import org.jetbrains.annotations.NotNull;


import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/** Test helpers: create schema once, clear data between tests without dropping tables. */
public final class SqliteSharedDatabaseSupport {

    private static final String DRIVER_CLASS = "org.sqlite.JDBC";
    private static final Logger LOGGER = Logger.getLogger(SqliteSharedDatabaseSupport.class.getName());

    /** Runs the real migration pipeline against the given SQLite file. */
    public static void createSchema(@NotNull Path sqliteFile) throws SQLException {
        loadDriver();
        String jdbcUrl = jdbcUrl(sqliteFile);
        try {
            SqliteSchemaMigrator.migrate(
                    jdbcUrl,
                    Path.of("sql/migrations"),
                    SqliteSchemaMigrator.defaultMigrations(),
                    LOGGER
            );
        } catch (IOException ex) {
            throw new SQLException(ex);
        }
    }

    /** Deletes all rows (FK-safe order); leaves tables and schema in place. */
    public static void clearAllData(@NotNull Path sqliteFile) throws SQLException {
        loadDriver();
        String jdbcUrl = jdbcUrl(sqliteFile);
        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = OFF");
                for (String sql : DELETE_ALL_ROWS_IN_ORDER) {
                    statement.executeUpdate(sql);
                }
                statement.execute("PRAGMA foreign_keys = ON");
                try {
                    statement.executeUpdate("DELETE FROM sqlite_sequence WHERE name = 'VACCINATION_RECORD'");
                } catch (SQLException ignored) {
                    // sqlite_sequence exists only after first AUTOINCREMENT use
                }
            }
            connection.commit();
        }
    }

    private static final String[] DELETE_ALL_ROWS_IN_ORDER = {
            "DELETE FROM VACCINATION_RECORD",
            "DELETE FROM PLAYER_DISEASE_LOOKUP",
            "DELETE FROM PLAYER_TREATMENT_LOOKUP",
            "DELETE FROM PLAYER_BLOODSTREAM",
            "DELETE FROM BLOCK_POSITION",
            "DELETE FROM DISEASE",
            "DELETE FROM SYMPTOM",
            "DELETE FROM TREATMENT",
            "DELETE FROM VACCINE",
    };

    private SqliteSharedDatabaseSupport() {
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException notFound) {
            throw new SQLException(notFound);
        }
    }

    static String jdbcUrl(@NotNull Path sqliteFile) {
        String url = sqliteFile.toAbsolutePath().toString();
        return url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
    }
}
