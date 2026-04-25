package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import com.minecraftcitiesnetwork.health.database.SqlSessionWrapper;
import com.minecraftcitiesnetwork.health.database.SqliteSharedDatabaseSupport;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.function.Function;

abstract class AbstractMapperTest {

    protected static Path dbFile;
    protected SqliteDatabase database;

    protected static void prepareDatabase(Path dir) throws SQLException {
        dbFile = dir.resolve("mapper-test.sqlite");
        SqliteSharedDatabaseSupport.createSchema(dbFile);
    }

    @BeforeEach
    void openDatabase() throws SQLException {
        SqliteSharedDatabaseSupport.clearAllData(dbFile);
        database = new SqliteDatabase("jdbc:sqlite:" + dbFile.toAbsolutePath());
    }

    @AfterEach
    void closeDatabase() {
        if (database != null) {
            database.close();
        }
    }

    protected void inSession(Consumer<SqlSessionWrapper> action) {
        try (SqlSessionWrapper wrapper = database.openSession();
             SqlSession session = wrapper.session()) {
            action.accept(wrapper);
            session.commit();
        }
    }

    protected <T> T inSessionReturning(Function<SqlSessionWrapper, T> action) {
        try (SqlSessionWrapper wrapper = database.openSession();
             SqlSession session = wrapper.session()) {
            T result = action.apply(wrapper);
            session.commit();
            return result;
        }
    }
}
