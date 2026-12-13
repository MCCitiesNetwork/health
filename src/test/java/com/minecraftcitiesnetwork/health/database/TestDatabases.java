package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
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

    /** Creates a database with the plugin's own migrations, and returns {@code file}. */
    public static @NotNull Path create(@NotNull Path file) throws IOException, SQLException {
        SqliteSchemaMigrator.migrate(file, Logger.getLogger("test"));
        return file;
    }

    /** Runs statements past the plugin, as another program using the file would. */
    public static void execute(@NotNull Path file, @NotNull String... statements) throws SQLException {
        try (Connection connection = DriverManager.getConnection(SqliteDatabase.jdbcUrl(file));
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }
}
