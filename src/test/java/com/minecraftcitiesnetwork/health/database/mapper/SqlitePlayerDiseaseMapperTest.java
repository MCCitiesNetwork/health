package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

class SqlitePlayerDiseaseMapperTest extends AbstractMapperTest {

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
            w.diseaseMapper().insert("cold");
            w.symptomMapper().insert("cough");
            w.symptomMapper().insert("fever");
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(player, "cold", "cough"));
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(player, "cold", "fever"));
        });

        List<PlayerDiseaseRow> rows = inSessionReturning(
                w -> w.playerDiseaseMapper().selectByPlayer(player));
        Assertions.assertEquals(2, rows.size());
        Set<String> symptomIds = rows.stream().map(PlayerDiseaseRow::symptomId).collect(Collectors.toSet());
        Assertions.assertEquals(Set.of("cough", "fever"), symptomIds);
        Assertions.assertTrue(rows.stream().allMatch(r -> r.playerUuid().equals(player)));
        Assertions.assertTrue(rows.stream().allMatch(r -> r.diseaseId().equals("cold")));
    }

    @Test
    void selectByPlayerDoesNotLeakOtherPlayersRows() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        inSession(w -> {
            w.diseaseMapper().insert("cold");
            w.symptomMapper().insert("cough");
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(playerA, "cold", "cough"));
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(playerB, "cold", "cough"));
        });

        List<PlayerDiseaseRow> rows = inSessionReturning(
                w -> w.playerDiseaseMapper().selectByPlayer(playerA));
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(playerA, rows.getFirst().playerUuid());
    }

    @Test
    void deleteByPlayerRemovesOnlyThatPlayer() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        inSession(w -> {
            w.diseaseMapper().insert("cold");
            w.symptomMapper().insert("cough");
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(playerA, "cold", "cough"));
            w.playerDiseaseMapper().insert(new PlayerDiseaseRow(playerB, "cold", "cough"));
        });
        inSession(w -> w.playerDiseaseMapper().deleteByPlayer(playerA));

        Assertions.assertTrue(inSessionReturning(w -> w.playerDiseaseMapper().selectByPlayer(playerA)).isEmpty());
        Assertions.assertEquals(1, inSessionReturning(w -> w.playerDiseaseMapper().selectByPlayer(playerB)).size());
    }
}
