package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

class SqliteTreatmentMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectAllIds() {
        inSession(w -> {
            w.treatmentMapper().insert("rest");
            w.treatmentMapper().insert("antibiotics");
        });
        List<String> ids = inSessionReturning(w -> w.treatmentMapper().selectAllIds());
        Assertions.assertEquals(2, ids.size());
        Assertions.assertTrue(ids.contains("rest"));
        Assertions.assertTrue(ids.contains("antibiotics"));
    }

    @Test
    void deleteByIdRemovesOnlyMatching() {
        inSession(w -> {
            w.treatmentMapper().insert("rest");
            w.treatmentMapper().insert("antibiotics");
        });
        inSession(w -> w.treatmentMapper().deleteById("rest"));
        List<String> ids = inSessionReturning(w -> w.treatmentMapper().selectAllIds());
        Assertions.assertEquals(List.of("antibiotics"), ids);
    }
}
