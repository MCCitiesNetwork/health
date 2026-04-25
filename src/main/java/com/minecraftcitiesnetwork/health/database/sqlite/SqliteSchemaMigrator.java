package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.MigrationStep;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public final class SqliteSchemaMigrator {

    private static final String DRIVER_CLASS = "org.sqlite.JDBC";

    private static final String BOOTSTRAP_DDL = """
            CREATE TABLE IF NOT EXISTS schema_version
            (
                version     INTEGER  NOT NULL PRIMARY KEY,
                description TEXT     NOT NULL,
                applied_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """;

    private static final String SELECT_VERSION = """
            SELECT COALESCE(MAX(version), 0) FROM schema_version
            """;

    private static final String INSERT_VERSION = """
            INSERT INTO schema_version (version, description) VALUES (?, ?)
            """;

    private static final List<MigrationStep> DEFAULT_MIGRATIONS = List.of(
            new MigrationStep(1, "initial schema", "V1__initial_schema.sql"),
            new MigrationStep(2, "player bloodstream", "V2__player_bloodstream.sql")
    );

    private SqliteSchemaMigrator() {
    }

    public static @NotNull List<MigrationStep> defaultMigrations() {
        return DEFAULT_MIGRATIONS;
    }

    public static void migrate(
            @NotNull String jdbcUrl,
            @NotNull Path baseResourceDir,
            @NotNull List<MigrationStep> steps,
            @NotNull Logger logger
    ) throws IOException, SQLException {
        Properties props = new Properties();
        PooledDataSource dataSource = new PooledDataSource(DRIVER_CLASS, jdbcUrl, props);
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute(BOOTSTRAP_DDL);
            }
            connection.commit();

            int currentVersion;
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery(SELECT_VERSION)) {
                rs.next();
                currentVersion = rs.getInt(1);
            }

            int maxSupportedVersion = steps.stream()
                    .mapToInt(MigrationStep::version)
                    .max()
                    .orElse(0);
            if (currentVersion > maxSupportedVersion) {
                throw new SQLException(
                        "Database schema version " + currentVersion
                                + " is newer than the maximum supported version "
                                + maxSupportedVersion
                                + ". Please update the plugin."
                );
            }

            for (MigrationStep step : steps) {
                if (step.version() <= currentVersion) {
                    continue;
                }
                String resourcePath = baseResourceDir.resolve(step.resourcePath()).toString().replace('\\', '/');
                String sql = loadResource(resourcePath);
                try (Statement statement = connection.createStatement()) {
                    for (String stmt : splitStatements(sql)) {
                        statement.execute(stmt);
                    }
                }
                try (PreparedStatement ps = connection.prepareStatement(INSERT_VERSION)) {
                    ps.setInt(1, step.version());
                    ps.setString(2, step.description());
                    ps.executeUpdate();
                }
                connection.commit();
                logger.info("Applied migration V" + step.version() + ": " + step.description());
            }
        } finally {
            dataSource.forceCloseAll();
        }
    }

    private static @NotNull List<String> splitStatements(@NotNull String sql) {
        // SQLite JDBC does not support multi-statement execute(). Split on ';'
        // at end-of-line. Migration SQL must not contain ';' inside string
        // literals or triggers; revisit if that changes.
        String stripped = stripLineComments(sql);
        String[] parts = stripped.split(";\\s*(\\r?\\n|$)");
        List<String> statements = new java.util.ArrayList<>(parts.length);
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
