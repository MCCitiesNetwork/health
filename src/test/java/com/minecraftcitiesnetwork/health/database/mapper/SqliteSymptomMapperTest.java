package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

class SqliteSymptomMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectAllIds() {
        inSession(w -> {
            w.symptomMapper().insert("cough");
            w.symptomMapper().insert("fever");
        });
        List<String> ids = inSessionReturning(w -> w.symptomMapper().selectAllIds());
        Assertions.assertEquals(2, ids.size());
        Assertions.assertTrue(ids.contains("cough"));
        Assertions.assertTrue(ids.contains("fever"));
    }

    @Test
    void deleteByIdRemovesOnlyMatching() {
        inSession(w -> {
            w.symptomMapper().insert("cough");
            w.symptomMapper().insert("fever");
        });
        inSession(w -> w.symptomMapper().deleteById("cough"));
        List<String> ids = inSessionReturning(w -> w.symptomMapper().selectAllIds());
        Assertions.assertEquals(List.of("fever"), ids);
    }
}
