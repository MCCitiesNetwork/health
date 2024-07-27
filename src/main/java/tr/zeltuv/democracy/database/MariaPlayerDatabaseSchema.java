package tr.zeltuv.democracy.database;

import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Vaccine;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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
            INSERT INTO DISEASE VALUES(?);
            """;

    private static final String DELETE_DISEASE = """
            DELETE FROM DISEASE WHERE disease_id = ?;
            """;


    private static final String CREATE_VACCINE_TABLE = """
            CREATE TABLE VACCINE (
                vaccine_id VARCHAR(255) NOT NULL
            );
            """;

    private static final String CREATE_VACCINE_CONSTRAINTS = """
            ALTER TABLE VACCINE ADD CONSTRAINT vaccine_pk PRIMARY KEY(vaccine_id);
            """;

    private static final String SELECT_VACCINES = """
            SELECT
                vaccine_id
            FROM
                VACCINE;
            """;

    private static final String INSERT_VACCINE = """
            INSERT INTO VACCINE VALUES(?);
            """;

    private static final String DELETE_VACCINE = """
            DELETE FROM VACCINE WHERE vaccine_id = ?;
            """;

    private static final String CREATE_VACCINATION_RECORD_TABLE = """
            CREATE TABLE VACCINATION_RECORD (
                vaccination_record_id INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
                player_uuid BINARY(16) NOT NULL,
                vaccine_id VARCHAR(255) NOT NULL,
                vaccine_expiry_date DATETIME NOT NULL
            );
            """;

    private static final String CREATE_VACCINATION_RECORD_CONSTRAINTS = """
            ALTER TABLE VACCINATION_RECORD
            ADD (
                CONSTRAINT vaccination_record_unique UNIQUE(player_uuid, vaccine_id, vaccine_expiry_date),
                CONSTRAINT vaccine_vaccine_record_fk FOREIGN KEY(vaccine_id) REFERENCES VACCINE(vaccine_id)
            );
            """;

    private static final String SELECT_VACCINE_RECORDS = """
            SELECT
                vaccine_id,
                vaccine_expiry_date
            FROM
                VACCINATION_RECORD
            WHERE
                player_uuid = ?;
            """;

    private static final String INSERT_VACCINE_RECORD = """
            INSERT INTO VACCINATION_RECORD VALUES(?, ?, ?);
            """;

    private static final String DELETE_VACCINE_RECORD = """
            DELETE FROM VACCINATION_RECORD WHERE player_uuid = ?;
            """;

    private static final String CREATE_PLAYER_DISEASE_LOOKUP_TABLE = """
            CREATE TABLE PLAYER_DISEASE_LOOKUP (
                player_uuid BINARY(16) NOT NULL,
                disease_id VARCHAR(255) NOT NULL
            );
            """;

    private static final String CREATE_PLAYER_DISEASE_LOOKUP_CONSTRAINTS = """
            ALTER TABLE PLAYER_DISEASE_LOOKUP
            ADD (
                CONSTRAINT player_pk PRIMARY KEY (player_uuid),
                CONSTRAINT unique_player_disease UNIQUE(player_uuid, disease_id),
                CONSTRAINT disease_player_fk FOREIGN KEY(disease_id) REFERENCES DISEASE(disease_id)
            );
            """;

    private static final String SELECT_PLAYER_DISEASE = """
            SELECT
                disease_id
            FROM
                PLAYER_DISEASE_LOOKUP
            WHERE
                player_uuid = ?;
            """;

    private static final String DELETE_PLAYER_DISEASE = """
            DELETE FROM PLAYER_DISEASE_LOOKUP WHERE player_uuid = ?;
            """;

    private static final String INSERT_PLAYER_DISEASE = """
            INSERT INTO PLAYER_DISEASE_LOOKUP VALUES (?, ?);
            """;

    private void updateModel(@Nonnull Connection connection,
                             @Nonnull Set<String> updated,
                             @Nonnull String rawSelectStatement,
                             @Nonnull String rawInsertStatement,
                             @Nonnull String rawDeleteStatement
    ) throws SQLException {
        Set<String> existing = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement(rawSelectStatement)) {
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
        if (!toRemove.isEmpty()) {
            try (PreparedStatement statementDelete = connection.prepareStatement(rawDeleteStatement)) {
                for (String id : toRemove) {
                    statementDelete.setString(1, id);
                    statementDelete.addBatch();
                }
                statementDelete.executeBatch();
            }
        }
        if (!toAdd.isEmpty()) {
            try (PreparedStatement statementAdd = connection.prepareStatement(rawInsertStatement)) {
                for (String id : toAdd) {
                    statementAdd.setString(1, id);
                    statementAdd.addBatch();
                }
                statementAdd.executeBatch();
            }
        }
    }


    @Override
    public void updateDiseases(@Nonnull Connection connection,
                               @NotNull Collection<Disease> diseases) throws SQLException {
        Set<String> ids = diseases.stream().map(Disease::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_DISEASES, INSERT_DISEASE, DELETE_DISEASE);
    }

    @Override
    public void updateVaccines(@Nonnull Connection connection,
                               @Nonnull Collection<Vaccine> vaccines) throws SQLException {
        Set<String> ids = vaccines.stream().map(Vaccine::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_VACCINES, INSERT_VACCINE, DELETE_VACCINE);
    }

    @Nonnull
    private Set<String> getDiseases(@Nonnull Connection connection, @Nonnull UUID playerUUID) throws SQLException {
        Set<String> diseases = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PLAYER_DISEASE)) {
            statement.setBytes(1, DatabaseUtil.getBytes(playerUUID));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String diseaseId = resultSet.getString(1);
                    diseases.add(diseaseId);
                }
            }
        }
        return diseases;
    }

    @Nonnull
    private Set<VaccineRecord> getVaccines(@Nonnull Connection connection,
                                           @Nonnull UUID playerUUID) throws SQLException {
        Set<VaccineRecord> vaccines = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_VACCINE_RECORDS)) {
            statement.setBytes(1, DatabaseUtil.getBytes(playerUUID));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String vaccineId = resultSet.getString(1);
                    Timestamp vaccineExpiry = resultSet.getTimestamp(2);
                    VaccineRecord vaccineRecord = new VaccineRecord(vaccineId, vaccineExpiry.toInstant());
                    vaccines.add(vaccineRecord);
                }
            }
        }
        return vaccines;
    }

    @NotNull
    @Override
    public PlayerData getPlayerData(@NotNull Connection connection, @Nonnull UUID playerUUID) throws SQLException {
        Set<String> diseases = getDiseases(connection, playerUUID);
        Set<VaccineRecord> vaccineRecords = getVaccines(connection, playerUUID);
        return new PlayerData(playerUUID, diseases, vaccineRecords);
    }

    @Override
    public void deletePlayerData(@NotNull Connection connection, @NotNull UUID playerUUID) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerUUID);
        try (PreparedStatement statementDeletePlayerDisease = connection.prepareStatement(DELETE_PLAYER_DISEASE);
             PreparedStatement statementDeletePlayerVaccineRecords = connection.prepareStatement(DELETE_VACCINE_RECORD)) {
            statementDeletePlayerDisease.setBytes(1, playerUuidBytes);
            statementDeletePlayerDisease.executeUpdate();
            statementDeletePlayerVaccineRecords.setBytes(1, playerUuidBytes);
            statementDeletePlayerVaccineRecords.executeUpdate();
        }
    }

    private void deletePlayerData(@Nonnull Connection connection,
                                  @Nonnull Collection<PlayerData> players) throws SQLException {
        try (PreparedStatement statementDeletePlayerDisease = connection.prepareStatement(DELETE_PLAYER_DISEASE);
             PreparedStatement statementDeletePlayerVaccineRecords = connection.prepareStatement(DELETE_VACCINE_RECORD)) {
            for (PlayerData data : players) {
                byte[] uuidBytes = DatabaseUtil.getBytes(data.uuid());
                statementDeletePlayerDisease.setBytes(1, uuidBytes);
                statementDeletePlayerDisease.addBatch();
                statementDeletePlayerVaccineRecords.setBytes(1, uuidBytes);
                statementDeletePlayerVaccineRecords.addBatch();
            }
            statementDeletePlayerDisease.executeBatch();
            statementDeletePlayerVaccineRecords.executeBatch();
        }
    }
    @Override
    public void savePlayerData(@NotNull Connection connection, @NotNull PlayerData playerData) throws SQLException {
        deletePlayerData(connection, playerData.uuid());
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
        try (PreparedStatement insertDiseaseStatement = connection.prepareStatement(INSERT_PLAYER_DISEASE);
             PreparedStatement insertVaccineStatement = connection.prepareStatement(INSERT_VACCINE_RECORD)) {
            // batching will re-use parameters, re-setting them will overwrite only.
            // no need to set the player uuid every batch
            insertDiseaseStatement.setBytes(1, playerUuidBytes);
            for (String diseaseId : playerData.diseases()) {
                insertDiseaseStatement.setString(2, diseaseId);
                insertDiseaseStatement.addBatch();
            }
            insertDiseaseStatement.executeBatch();
            insertVaccineStatement.setBytes(1, playerUuidBytes);
            for (VaccineRecord vaccineRecord : playerData.vaccines().values()) {
                String vaccineId = vaccineRecord.vaccineId();
                Timestamp timestamp = Timestamp.from(vaccineRecord.protectionExpiry());
                insertVaccineStatement.setString(2, vaccineId);
                insertVaccineStatement.setTimestamp(3, timestamp);
            }
            insertVaccineStatement.executeBatch();
        }
    }

    @Override
    public void savePlayerData(@NotNull Connection connection,
                               @NotNull Collection<PlayerData> playerDatas) throws SQLException {
        deletePlayerData(connection, playerDatas);
        try (PreparedStatement insertDiseaseStatement = connection.prepareStatement(INSERT_PLAYER_DISEASE);
             PreparedStatement insertVaccineStatement = connection.prepareStatement(INSERT_VACCINE_RECORD)) {
            for (PlayerData playerData : playerDatas) {
                byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
                // batching will re-use parameters, re-setting them will overwrite only.
                // no need to set the player uuid every batch
                insertDiseaseStatement.setBytes(1, playerUuidBytes);
                for (String diseaseId : playerData.diseases()) {
                    insertDiseaseStatement.setString(2, diseaseId);
                    insertDiseaseStatement.addBatch();
                }
                insertDiseaseStatement.executeBatch();
                insertVaccineStatement.setBytes(1, playerUuidBytes);
                for (VaccineRecord vaccineRecord : playerData.vaccines().values()) {
                    String vaccineId = vaccineRecord.vaccineId();
                    Timestamp timestamp = Timestamp.from(vaccineRecord.protectionExpiry());
                    insertVaccineStatement.setString(2, vaccineId);
                    insertVaccineStatement.setTimestamp(3, timestamp);
                    insertVaccineStatement.addBatch();
                }
                insertVaccineStatement.executeBatch();
            }
        }
    }

    @Override
    public void initializeSchema(@NotNull Connection connection) throws SQLException {
        List<String> sqlCommands = List.of(
                CREATE_DISEASE_TABLE, CREATE_DISEASE_CONSTRAINTS,
                CREATE_VACCINE_TABLE, CREATE_VACCINE_CONSTRAINTS,
                CREATE_VACCINATION_RECORD_TABLE, CREATE_VACCINATION_RECORD_CONSTRAINTS,
                CREATE_PLAYER_DISEASE_LOOKUP_TABLE, CREATE_PLAYER_DISEASE_LOOKUP_CONSTRAINTS
        );
        for (String command : sqlCommands) {
            try (PreparedStatement statement = connection.prepareStatement(command)) {
                statement.executeUpdate();
            }
        }
    }
}
