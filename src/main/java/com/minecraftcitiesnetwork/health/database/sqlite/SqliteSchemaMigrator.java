package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.UnaryOperator;
import java.util.logging.Logger;

public final class SqliteSchemaMigrator {

    private static final String MIGRATIONS_DIR = "sql/migrations/";
    private static final String LEGACY_VERSION_TABLE = "schema_version";
    private static final String VERSION_TABLE = "health_schema_version";

    /** V3 renames every table, so an older Health cannot open the database afterwards. */
    private static final int RENAMED_IN_VERSION = 3;

    private static final String BOOTSTRAP_DDL = """
            CREATE TABLE IF NOT EXISTS health_schema_version
            (
                version     INTEGER  NOT NULL PRIMARY KEY,
                description TEXT     NOT NULL,
                applied_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """;

    private static final String INSERT_VERSION = """
            INSERT INTO health_schema_version (version, description) VALUES (?, ?)
            """;

    private static final List<MigrationStep> MIGRATIONS = List.of(
            new MigrationStep(1, "initial schema", "V1__initial_schema.sql"),
            new MigrationStep(2, "player bloodstream", "V2__player_bloodstream.sql"),
            new MigrationStep(RENAMED_IN_VERSION, "pascal case tables", "V3__pascal_case_tables.sql"),
            new MigrationStep(4, "diseases without symptoms", "V4__diseases_without_symptoms.sql")
    );
    private static final int LATEST_VERSION = MIGRATIONS.getLast().version();

    private SqliteSchemaMigrator() {
    }

    private record MigrationStep(int version, @NotNull String description, @NotNull String resourcePath) {
    }

    /**
     * Copies a database that is about to change, then applies each migration it does not have yet.
     *
     * @return whether this was a 4.x database, whose tables have now been renamed
     */
    public static boolean migrate(@NotNull Path file, @NotNull Logger logger) throws IOException, SQLException {
        return migrate(file, logger, SqliteSchemaMigrator::unusedCopyName);
    }

    static boolean migrate(@NotNull Path file, @NotNull Logger logger, @NotNull UnaryOperator<Path> copyName)
            throws IOException, SQLException {
        try (Connection connection = new UnpooledDataSource(SqliteDatabase.DRIVER_CLASS,
                SqliteDatabase.jdbcUrl(file), new Properties()).getConnection()) {
            int oldVersion = storedVersion(connection);
            if (oldVersion > LATEST_VERSION) {
                throw new SQLException("Database schema version " + oldVersion
                        + " is newer than the maximum supported version " + LATEST_VERSION
                        + ". Please update the plugin.");
            }
            if (oldVersion > 0 && oldVersion < LATEST_VERSION) {
                // Outside a transaction, which VACUUM INTO needs.
                Path copy = copyName.apply(file);
                copyDatabase(connection, copy);
                logger.info("Copied the database to " + copy + " before upgrading it");
            }

            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                if (hasTable(connection, LEGACY_VERSION_TABLE) && !hasTable(connection, VERSION_TABLE)) {
                    statement.execute("ALTER TABLE " + LEGACY_VERSION_TABLE + " RENAME TO " + VERSION_TABLE);
                }
                statement.execute(BOOTSTRAP_DDL);
            }
            connection.commit();

            for (MigrationStep step : MIGRATIONS) {
                if (step.version() > oldVersion) {
                    apply(connection, step);
                    logger.info("Applied migration V" + step.version() + ": " + step.description());
                }
            }
            return oldVersion > 0 && oldVersion < RENAMED_IN_VERSION;
        }
    }

    private static void apply(@NotNull Connection connection, @NotNull MigrationStep step)
            throws IOException, SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : splitStatements(loadResource(MIGRATIONS_DIR + step.resourcePath()))) {
                statement.execute(sql);
            }
        }
        try (PreparedStatement ps = connection.prepareStatement(INSERT_VERSION)) {
            ps.setInt(1, step.version());
            ps.setString(2, step.description());
            ps.executeUpdate();
        }
        connection.commit();
    }

    /** The schema version the database is at, under either name of the version table, or 0 when it is new. */
    private static int storedVersion(@NotNull Connection connection) throws SQLException {
        String table = hasTable(connection, VERSION_TABLE) ? VERSION_TABLE : LEGACY_VERSION_TABLE;
        if (!hasTable(connection, table)) {
            return 0;
        }
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COALESCE(MAX(version), 0) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static boolean hasTable(@NotNull Connection connection, @NotNull String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** VACUUM INTO reads through the write-ahead log, which copying the file alone would miss. */
    private static void copyDatabase(@NotNull Connection connection, @NotNull Path copy) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("VACUUM INTO ?")) {
            ps.setString(1, copy.toString());
            ps.execute();
        } catch (SQLException ex) {
            throw new SQLException("Could not copy the database to " + copy + ", so it was not migrated", ex);
        }
    }

    // An earlier copy may be the only good one, so it is never replaced.
    private static @NotNull Path unusedCopyName(@NotNull Path database) {
        String stem = database.getFileName().toString().replaceFirst("\\.[^.]*$", "");
        stem += "-pre-v" + LATEST_VERSION;
        Path copy = database.resolveSibling(stem + ".db");
        for (int number = 2; Files.exists(copy); number++) {
            copy = database.resolveSibling(stem + "-" + number + ".db");
        }
        return copy;
    }

    private static @NotNull List<String> splitStatements(@NotNull String sql) {
        // SQLite JDBC does not support multi-statement execute(). Split on ';'
        // at end-of-line. Migration SQL must not contain ';' inside string
        // literals or triggers; revisit if that changes.
        String stripped = stripLineComments(sql);
        String[] parts = stripped.split(";\\s*(\\r?\\n|$)");
        List<String> statements = new ArrayList<>(parts.length);
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                statements.add(trimmed);
            }
        }
        return statements;
    }

    private static @NotNull String stripLineComments(@NotNull String sql) {
        StringBuilder out = new StringBuilder(sql.length());
        for (String line : sql.split("\\r?\\n", -1)) {
            int idx = line.indexOf("--");
            out.append(idx >= 0 ? line.substring(0, idx) : line).append('\n');
        }
        return out.toString();
    }

    private static @NotNull String loadResource(@NotNull String resourcePath) throws IOException {
        try (InputStream is = SqliteSchemaMigrator.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Migration resource not found: " + resourcePath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
