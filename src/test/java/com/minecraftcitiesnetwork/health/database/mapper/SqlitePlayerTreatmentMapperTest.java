package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

class SqlitePlayerTreatmentMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    @Test
    void insertAndSelectByPlayer() {
        UUID player = UUID.randomUUID();
        inSession(w -> {
            w.treatmentMapper().insert("rest");
            w.symptomMapper().insert("drowsy");
            w.symptomMapper().insert("nausea");
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(player, "rest", "drowsy"));
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(player, "rest", "nausea"));
        });

        List<PlayerTreatmentRow> rows = inSessionReturning(
                w -> w.playerTreatmentMapper().selectByPlayer(player));
        Assertions.assertEquals(2, rows.size());
        Set<String> symptomIds = rows.stream().map(PlayerTreatmentRow::symptomId).collect(Collectors.toSet());
        Assertions.assertEquals(Set.of("drowsy", "nausea"), symptomIds);
        Assertions.assertTrue(rows.stream().allMatch(r -> r.playerUuid().equals(player)));
        Assertions.assertTrue(rows.stream().allMatch(r -> r.treatmentId().equals("rest")));
    }

    @Test
    void selectByPlayerDoesNotLeakOtherPlayersRows() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        inSession(w -> {
            w.treatmentMapper().insert("rest");
            w.symptomMapper().insert("drowsy");
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(playerA, "rest", "drowsy"));
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(playerB, "rest", "drowsy"));
        });

        List<PlayerTreatmentRow> rows = inSessionReturning(
                w -> w.playerTreatmentMapper().selectByPlayer(playerA));
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(playerA, rows.getFirst().playerUuid());
    }

    @Test
    void deleteByPlayerRemovesOnlyThatPlayer() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        inSession(w -> {
            w.treatmentMapper().insert("rest");
            w.symptomMapper().insert("drowsy");
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(playerA, "rest", "drowsy"));
            w.playerTreatmentMapper().insert(new PlayerTreatmentRow(playerB, "rest", "drowsy"));
        });
        inSession(w -> w.playerTreatmentMapper().deleteByPlayer(playerA));

        Assertions.assertTrue(inSessionReturning(w -> w.playerTreatmentMapper().selectByPlayer(playerA)).isEmpty());
        Assertions.assertEquals(1, inSessionReturning(w -> w.playerTreatmentMapper().selectByPlayer(playerB)).size());
    }
}
