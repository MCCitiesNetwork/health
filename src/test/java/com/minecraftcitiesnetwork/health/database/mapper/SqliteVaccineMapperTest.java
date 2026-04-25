package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

class SqliteVaccineMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectAllIds() {
        inSession(w -> {
            w.vaccineMapper().insert("covax");
            w.vaccineMapper().insert("flushot");
        });
        List<String> ids = inSessionReturning(w -> w.vaccineMapper().selectAllIds());
        Assertions.assertEquals(2, ids.size());
        Assertions.assertTrue(ids.contains("covax"));
        Assertions.assertTrue(ids.contains("flushot"));
    }

    @Test
    void deleteByIdRemovesOnlyMatching() {
        inSession(w -> {
            w.vaccineMapper().insert("covax");
            w.vaccineMapper().insert("flushot");
        });
        inSession(w -> w.vaccineMapper().deleteById("covax"));
        List<String> ids = inSessionReturning(w -> w.vaccineMapper().selectAllIds());
        Assertions.assertEquals(List.of("flushot"), ids);
    }
}
