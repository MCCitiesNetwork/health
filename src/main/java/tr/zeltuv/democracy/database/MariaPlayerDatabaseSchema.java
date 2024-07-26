package tr.zeltuv.democracy.database;

import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.player.PlayerData;
import tr.zeltuv.democracy.disease.Disease;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class MariaPlayerDatabaseSchema extends MariaSchema implements PlayerDatabaseSchema {

    private static final String CREATE_DISEASE_TABLE = """
            CREATE TABLE DISEASE (
                disease_id VARCHAR(255) NOT NULL
            );
            """;

    private static final String CREATE_DISEASE_CONSTRAINTS = """
            ALTER TABLE DISEASE ADD CONSTRAINT disease_pk PRIMARY KEY(disease_id);
            """;
    private static final String SELECT_DISEASES = """
            SELECT
                disease_id
            FROM
                DISEASE;
            """;

    private static final String INSERT_DISEASE = """
            INSERT INTO DISEASE VALUES ?;
            """;

    private static final String DELETE_DISEASE = """
            DELETE FROM DISEASE WHERE disease_id = ?;
            """;

    private static final String CREATE_PLAYER_TABLE = """
            CREATE TABLE PLAYER (
                player_uuid BINARY(16) NOT NULL,
                disease_id VARCHAR(255) NOT NULL
            );
            """;

    private static final String CREATE_PLAYER_CONSTRAINTS = """
            ALTER TABLE PLAYER
            ADD (
                CONSTRAINT player_pk PRIMARY KEY (player_uuid),
                CONSTRAINT unique_player_disease UNIQUE(player_uuid, disease_id),
                CONSTRAINT disease_player_fk FOREIGN KEY(disease_id) REFERENCES DISEASE(disease_id)
            );
            """;

    private static final String SELECT_PLAYER = """
            SELECT
                disease_id
            FROM
                PLAYER
            WHERE
                player_uuid = ?;
            """;

    private static final String DELETE_PLAYER = """
            DELETE FROM PLAYER WHERE player_uuid = ?;
            """;

    private static final String INSERT_PLAYER = """
            INSERT INTO PLAYER VALUES (?, ?);
            """;


    @Override
    public void updateDiseases(@Nonnull Connection connection,
                               @NotNull Collection<Disease> diseases) throws SQLException {
        Set<String> existing = new HashSet<>();
        Set<String> updated = diseases.stream().map(Disease::getId).collect(Collectors.toUnmodifiableSet());
        try (PreparedStatement statement = connection.prepareStatement(SELECT_DISEASES)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    existing.add(resultSet.getString(1));
                }
            }
        }
        if (existing.size() == updated.size() && existing.containsAll(updated)) {
            return;
        }
        List<String> toRemove = new ArrayList<>();
        for (String s : existing) {
            if (!updated.contains(s)) {
                toRemove.add(s);
            }
        }
        List<String> toAdd = new ArrayList<>();
        for (String s : updated) {
            if (!existing.contains(s)) {
                toAdd.add(s);
            }
        }
        try (PreparedStatement statementDelete = connection.prepareStatement(DELETE_DISEASE);
             PreparedStatement statementAdd = connection.prepareStatement(INSERT_DISEASE)) {
            for (String diseaseId : toRemove) {
                statementDelete.setString(1, diseaseId);
                statementDelete.addBatch();
            }
            statementDelete.executeUpdate();
            for (String diseaseId : toAdd) {
                statementAdd.setString(1, diseaseId);
                statementAdd.addBatch();
            }
            statementAdd.executeUpdate();
        }
    }

    @NotNull
    @Override
    public PlayerData getPlayerData(@NotNull Connection connection, @Nonnull UUID playerUUID) throws SQLException {
        Set<String> diseases = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PLAYER)) {
            statement.setBytes(1, DatabaseUtil.getBytes(playerUUID));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String diseaseId = resultSet.getString(1);
                    diseases.add(diseaseId);
                }
            }
        }
        return new PlayerData(playerUUID, diseases);
    }

    @Override
    public void deletePlayerData(@NotNull Connection connection, @NotNull UUID playerUUID) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerUUID);
        try (PreparedStatement statement = connection.prepareStatement(DELETE_PLAYER)) {
            statement.setBytes(1, playerUuidBytes);
            statement.executeUpdate();
        }
    }

    @Override
    public void savePlayerData(@NotNull Connection connection, @NotNull PlayerData playerData) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
        try (PreparedStatement deleteStatement = connection.prepareStatement(DELETE_PLAYER);
             PreparedStatement insertStatement = connection.prepareStatement(INSERT_PLAYER)) {
            deleteStatement.setBytes(1, playerUuidBytes);
            deleteStatement.executeUpdate();

            // batching will re-use parameters, re-setting them will overwrite only.
            // no need to set the player uuid every batch
            insertStatement.setBytes(1, playerUuidBytes);
            for (String diseaseId : playerData.diseases()) {
                insertStatement.setString(2, diseaseId);
                insertStatement.addBatch();
            }
            insertStatement.executeUpdate();
        }
    }

    @Override
    public void savePlayerData(@NotNull Connection connection,
                               @NotNull Collection<PlayerData> playerDatas) throws SQLException {
        try (PreparedStatement deleteStatement = connection.prepareStatement(DELETE_PLAYER);
             PreparedStatement insertStatement = connection.prepareStatement(INSERT_PLAYER)) {
            for (PlayerData playerData : playerDatas) {
                byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
                deleteStatement.setBytes(1, playerUuidBytes);
                deleteStatement.addBatch();
            }
            deleteStatement.executeUpdate();
            for (PlayerData playerData : playerDatas) {
                byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
                // batching will re-use parameters, re-setting them will overwrite only.
                // no need to set the player uuid every batch
                insertStatement.setBytes(1, playerUuidBytes);
                for (String diseaseId : playerData.diseases()) {
                    insertStatement.setString(2, diseaseId);
                    insertStatement.addBatch();
                }
                insertStatement.executeBatch();
            }
        }
    }

    @Override
    public void initializeSchema(@NotNull Connection connection) throws SQLException {
        try (PreparedStatement createDiseaseStatement = connection.prepareStatement(CREATE_DISEASE_TABLE);
             PreparedStatement createDiseaseConstraintsStatement = connection.prepareStatement(
                     CREATE_DISEASE_CONSTRAINTS);
             PreparedStatement createPlayerStatement = connection.prepareStatement(CREATE_PLAYER_TABLE);
             PreparedStatement createPlayerConstraintStatement = connection.prepareStatement(CREATE_PLAYER_CONSTRAINTS)) {
            createDiseaseStatement.execute();
            createDiseaseConstraintsStatement.execute();
            createPlayerStatement.execute();
            createPlayerConstraintStatement.execute();
        }
    }
}
