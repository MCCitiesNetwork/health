package com.minecraftcitiesnetwork.health.database.mapper;

import com.minecraftcitiesnetwork.health.database.SqliteSharedDatabaseSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

class SqliteVaccinationRecordMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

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
        String jdbcUrl = SqliteSharedDatabaseSupport.jdbcUrl(dbFile);
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement stmt = connection.createStatement()) {
            byte[] uuidBytes = uuidToBytes(player);
            stmt.execute(
                    "INSERT INTO VaccinationRecord(playerUuid, vaccineId, vaccineExpiryDate) VALUES ("
                            + "x'" + bytesToHex(uuidBytes) + "', 'covax', '" + expiry.toEpochMilli() + "')"
            );
        }

        List<VaccinationRecordRow> rows = inSessionReturning(
                w -> w.vaccinationRecordMapper().selectByPlayer(player));
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(expiry, rows.getFirst().vaccineExpiryDate());
    }

    private static byte[] uuidToBytes(UUID uuid) {
        byte[] out = new byte[16];
        long msb = uuid.getMostSignificantBits();
        long lsb = uuid.getLeastSignificantBits();
        for (int i = 0; i < 8; i++) {
            out[i] = (byte) (msb >>> ((7 - i) * 8));
            out[i + 8] = (byte) (lsb >>> ((7 - i) * 8));
        }
        return out;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
