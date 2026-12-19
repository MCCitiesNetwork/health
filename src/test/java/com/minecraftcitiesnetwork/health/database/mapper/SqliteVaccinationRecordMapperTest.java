package com.minecraftcitiesnetwork.health.database.mapper;

import com.minecraftcitiesnetwork.health.database.AbstractDatabaseTest;
import com.minecraftcitiesnetwork.health.database.TestDatabases;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

class SqliteVaccinationRecordMapperTest extends AbstractDatabaseTest {

    @Test
    void instantHandlerParsesEpochMillisLegacyFormat() throws SQLException {
        UUID player = UUID.randomUUID();
        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        inSession(w -> w.vaccineMapper().insert("covax"));
        // Write raw epoch-millis text to simulate legacy rows written by the pre-MyBatis code.
        TestDatabases.execute(this.databaseFile, "INSERT INTO VaccinationRecord(playerUuid, vaccineId, vaccineExpiryDate) VALUES (x'"
                + player.toString().replace("-", "") + "', 'covax', '" + expiry.toEpochMilli() + "')");

        List<VaccinationRecordRow> rows = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(player));
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(expiry, rows.getFirst().vaccineExpiryDate());
    }
}
