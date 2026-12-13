package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;
import org.jetbrains.annotations.NotNull;

public final class TestDatabases {

    private TestDatabases() {
    }

    public static @NotNull String jdbcUrl(@NotNull Path file) {
        return "jdbc:sqlite:" + file.toAbsolutePath();
    }

    /** Creates a database with the plugin's own migrations, and returns its JDBC URL. */
    public static @NotNull String create(@NotNull Path file) throws IOException, SQLException {
        String jdbcUrl = jdbcUrl(file);
        SqliteSchemaMigrator.migrate(jdbcUrl, Logger.getLogger("test"));
        return jdbcUrl;
    }

    /** Runs statements past the plugin, as another program using the file would. */
    public static void execute(@NotNull String jdbcUrl, @NotNull String... statements) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }
}
