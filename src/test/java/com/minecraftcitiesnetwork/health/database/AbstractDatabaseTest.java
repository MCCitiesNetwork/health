package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

/** Gives each test a new, migrated SQLite file. */
public abstract class AbstractDatabaseTest {

    @TempDir
    private Path folder;

    protected Path databaseFile;
    protected SqliteDatabase database;

    @BeforeEach
    void openDatabase() throws IOException, SQLException {
        this.databaseFile = TestDatabases.create(this.folder.resolve("database.db"));
        this.database = new SqliteDatabase(this.databaseFile);
    }

    @AfterEach
    void closeDatabase() {
        this.database.close();
    }

    protected void inSession(@NotNull Consumer<SqlSessionWrapper> action) {
        inSessionReturning(session -> {
            action.accept(session);
            return null;
        });
    }

    protected <T> T inSessionReturning(@NotNull Function<SqlSessionWrapper, T> action) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            T result = action.apply(session);
            session.commit();
            return result;
        }
    }
}
