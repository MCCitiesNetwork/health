package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Test helpers: create schema once, clear data between tests without dropping tables. */
public final class SqliteSharedDatabaseSupport {

    private static final SqlitePlayerDatabaseSchema PLAYER_SCHEMA = new SqlitePlayerDatabaseSchema();
    private static final SqliteBlockDatabaseSchema BLOCK_SCHEMA = new SqliteBlockDatabaseSchema();

    /** Same DDL as {@link DatabaseAdapterUtil}; call once per test class (e.g. from {@code @BeforeAll}). */
    public static void createSchema(@Nonnull Path sqliteFile) throws SQLException {
        loadDriver();
        String jdbcUrl = jdbcUrl(sqliteFile);
        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            connection.setAutoCommit(false);
            PLAYER_SCHEMA.initializeSchema(connection);
            BLOCK_SCHEMA.initializeSchema(connection);
            connection.commit();
        }
    }

    /** Deletes all rows (FK-safe order); leaves tables and schema in place. */
    public static void clearAllData(@Nonnull Path sqliteFile) throws SQLException {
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
            Class.forName(PLAYER_SCHEMA.driverClassName());
        } catch (ClassNotFoundException notFound) {
            throw new SQLException(notFound);
        }
    }

    private static String jdbcUrl(@Nonnull Path sqliteFile) {
        return PLAYER_SCHEMA.formatJdbcUrl(sqliteFile.toAbsolutePath().toString());
    }
}
