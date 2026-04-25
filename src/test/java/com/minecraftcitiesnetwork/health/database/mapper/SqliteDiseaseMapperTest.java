package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

class SqliteDiseaseMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectAllIds() {
        inSession(w -> {
            w.diseaseMapper().insert("cold");
            w.diseaseMapper().insert("flu");
        });
        List<String> ids = inSessionReturning(w -> w.diseaseMapper().selectAllIds());
        Assertions.assertEquals(2, ids.size());
        Assertions.assertTrue(ids.contains("cold"));
        Assertions.assertTrue(ids.contains("flu"));
    }

    @Test
    void deleteByIdRemovesOnlyMatching() {
        inSession(w -> {
            w.diseaseMapper().insert("cold");
            w.diseaseMapper().insert("flu");
        });
        inSession(w -> w.diseaseMapper().deleteById("cold"));
        List<String> ids = inSessionReturning(w -> w.diseaseMapper().selectAllIds());
        Assertions.assertEquals(List.of("flu"), ids);
    }

    @Test
    void selectAllIdsOnEmptyTableIsEmpty() {
        List<String> ids = inSessionReturning(w -> w.diseaseMapper().selectAllIds());
        Assertions.assertTrue(ids.isEmpty());
    }
}
