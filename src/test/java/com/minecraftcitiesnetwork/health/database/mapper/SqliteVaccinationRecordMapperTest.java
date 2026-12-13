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
    void insertAndSelectByPlayerRoundTripsInstant() {
        UUID player = UUID.randomUUID();
        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        inSession(w -> {
            w.vaccineMapper().insert("covax");
            w.vaccinationRecordMapper().insert(new VaccinationRecordRow(player, "covax", expiry));
        });

        List<VaccinationRecordRow> rows = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(player));
        Assertions.assertEquals(1, rows.size());
        VaccinationRecordRow row = rows.getFirst();
        Assertions.assertEquals(player, row.playerUuid());
        Assertions.assertEquals("covax", row.vaccineId());
        Assertions.assertEquals(expiry, row.vaccineExpiryDate());
    }

    @Test
    void selectByPlayerReturnsOnlyThatPlayersRows() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        inSession(w -> {
            w.vaccineMapper().insert("covax");
            w.vaccinationRecordMapper().insert(new VaccinationRecordRow(playerA, "covax", expiry));
            w.vaccinationRecordMapper().insert(new VaccinationRecordRow(playerB, "covax", expiry));
        });

        List<VaccinationRecordRow> rowsA = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(playerA));
        Assertions.assertEquals(1, rowsA.size());
        Assertions.assertEquals(playerA, rowsA.getFirst().playerUuid());
    }

    @Test
    void deleteByPlayerRemovesAllRowsForThatPlayer() {
        UUID player = UUID.randomUUID();
        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        inSession(w -> {
            w.vaccineMapper().insert("covax");
            w.vaccineMapper().insert("flushot");
            w.vaccinationRecordMapper().insert(new VaccinationRecordRow(player, "covax", expiry));
            w.vaccinationRecordMapper().insert(new VaccinationRecordRow(player, "flushot", expiry));
        });
        inSession(w -> w.vaccinationRecordMapper().deleteByPlayer(player));

        List<VaccinationRecordRow> rows = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(player));
        Assertions.assertTrue(rows.isEmpty());
    }

    @Test
    void instantHandlerParsesEpochMillisLegacyFormat() throws SQLException {
        UUID player = UUID.randomUUID();
        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        inSession(w -> w.vaccineMapper().insert("covax"));
        // Write raw epoch-millis text to simulate legacy rows written by the pre-MyBatis code.
        TestDatabases.execute(this.jdbcUrl, "INSERT INTO VaccinationRecord(playerUuid, vaccineId, vaccineExpiryDate) VALUES (x'"
                + player.toString().replace("-", "") + "', 'covax', '" + expiry.toEpochMilli() + "')");

        List<VaccinationRecordRow> rows = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(player));
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(expiry, rows.getFirst().vaccineExpiryDate());
    }
}
