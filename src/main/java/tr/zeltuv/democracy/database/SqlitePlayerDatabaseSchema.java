package tr.zeltuv.democracy.database;

import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class SqlitePlayerDatabaseSchema extends SqliteSchema implements PlayerDatabaseSchema {

    private static final String SELECT_DISEASES = """
            SELECT
                disease_id
            FROM
                DISEASE;
            """;

    private static final String INSERT_DISEASE = """
            INSERT INTO DISEASE(disease_id) VALUES(?);
            """;

    private static final String DELETE_DISEASE = """
            DELETE FROM DISEASE WHERE disease_id = ?;
            """;

    private static final String SELECT_SYMPTOMS = """
            SELECT symptom_id FROM SYMPTOM;
            """;

    private static final String INSERT_SYMPTOM = """
            INSERT INTO SYMPTOM(symptom_id) VALUES(?);
            """;

    private static final String DELETE_SYMPTOM = """
            DELETE FROM SYMPTOM WHERE symptom_id = ?;
            """;

    private static final String SELECT_TREATMENTS = """
            SELECT treatment_id FROM TREATMENT;
            """;

    private static final String INSERT_TREATMENT = """
            INSERT INTO TREATMENT(treatment_id) VALUES(?);
            """;

    private static final String DELETE_TREATMENT = """
            DELETE FROM TREATMENT WHERE treatment_id = ?;
            """;

    private static final String SELECT_VACCINES = """
            SELECT
                vaccine_id
            FROM
                VACCINE;
            """;

    private static final String INSERT_VACCINE = """
            INSERT INTO VACCINE(vaccine_id) VALUES(?);
            """;

    private static final String DELETE_VACCINE = """
            DELETE FROM VACCINE WHERE vaccine_id = ?;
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
            INSERT INTO VACCINATION_RECORD (player_uuid, vaccine_id, vaccine_expiry_date) VALUES(?, ?, ?);
            """;

    private static final String DELETE_VACCINE_RECORD = """
            DELETE FROM VACCINATION_RECORD WHERE player_uuid = ?;
            """;

    private static final String SELECT_PLAYER_DISEASE = """
            SELECT
                disease_id, symptom_id
            FROM
                PLAYER_DISEASE_LOOKUP
            WHERE
                player_uuid = ?;
            """;

    private static final String DELETE_PLAYER_DISEASE = """
            DELETE FROM PLAYER_DISEASE_LOOKUP WHERE player_uuid = ?;
            """;

    private static final String INSERT_PLAYER_DISEASE = """
            INSERT INTO PLAYER_DISEASE_LOOKUP VALUES (?, ?, ?);
            """;

    private static final String SELECT_PLAYER_TREATMENT = """
            SELECT
                treatment_id, symptom_id
            FROM
                PLAYER_TREATMENT_LOOKUP
            WHERE
                player_uuid = ?;
            """;

    private static final String DELETE_PLAYER_TREATMENT = """
            DELETE FROM PLAYER_TREATMENT_LOOKUP WHERE player_uuid = ?;
            """;

    private static final String INSERT_PLAYER_TREATMENT = """
            INSERT INTO PLAYER_TREATMENT_LOOKUP VALUES (?, ?, ?);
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
        Set<String> ids = diseases.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_DISEASES, INSERT_DISEASE, DELETE_DISEASE);
    }

    @Override
    public void updateTreatments(@NotNull Connection connection,
                                 @NotNull Collection<Treatment> treatments) throws SQLException {
        Set<String> ids = treatments.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_TREATMENTS, INSERT_TREATMENT, DELETE_TREATMENT);
    }

    @Override
    public void updateSymptoms(@NotNull Connection connection,
                               @NotNull Collection<Symptom> symptoms) throws SQLException {
        Set<String> ids = symptoms.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_SYMPTOMS, INSERT_SYMPTOM, DELETE_SYMPTOM);
    }

    @Override
    public void updateVaccines(@Nonnull Connection connection,
                               @Nonnull Collection<Vaccine> vaccines) throws SQLException {
        Set<String> ids = vaccines.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        updateModel(connection, ids, SELECT_VACCINES, INSERT_VACCINE, DELETE_VACCINE);
    }

    private Collection<SymptomHolderData> getSymptomHolderData(@Nonnull PreparedStatement statement,
                                                               @Nonnull UUID playerUUID) throws SQLException {
        Map<String, SymptomHolderData> symptomHolders = new HashMap<>();
        statement.setBytes(1, DatabaseUtil.getBytes(playerUUID));
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String diseaseId = resultSet.getString(1);
                String symptomId = resultSet.getString(2);
                symptomHolders.computeIfAbsent(diseaseId, SymptomHolderData::new).addSymptom(symptomId);
            }
        }
        return symptomHolders.values();
    }

    private Collection<SymptomHolderData> getTreatments(@Nonnull Connection connection,
                                                        @Nonnull UUID playerUUID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PLAYER_TREATMENT)) {
            return getSymptomHolderData(statement, playerUUID);
        }
    }

    @Nonnull
    private Collection<SymptomHolderData> getDiseases(@Nonnull Connection connection,
                                                      @Nonnull UUID playerUUID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PLAYER_DISEASE)) {
            return getSymptomHolderData(statement, playerUUID);
        }
    }

    @Nonnull
    private static Instant parseVaccineExpiry(@Nonnull String raw) throws SQLException {
        String trimmed = raw.trim();
        if (!trimmed.isEmpty() && trimmed.chars().allMatch(Character::isDigit)) {
            try {
                return Instant.ofEpochMilli(Long.parseLong(trimmed));
            } catch (NumberFormatException ex) {
                throw new SQLException("Cannot parse vaccine expiry: " + raw, ex);
            }
        }
        try {
            return Instant.parse(trimmed);
        } catch (DateTimeParseException ignored) {
            try {
                String normalized = trimmed.indexOf('T') >= 0 ? trimmed.replace('T', ' ') : trimmed;
                return Timestamp.valueOf(normalized).toInstant();
            } catch (IllegalArgumentException ex) {
                throw new SQLException("Cannot parse vaccine expiry: " + raw, ex);
            }
        }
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
                    String expiryRaw = resultSet.getString(2);
                    if (expiryRaw == null) {
                        throw new SQLException("Vaccine expiry is null for vaccine " + vaccineId);
                    }
                    Instant vaccineExpiry = parseVaccineExpiry(expiryRaw);
                    VaccineRecord vaccineRecord = new VaccineRecord(vaccineId, vaccineExpiry);
                    vaccines.add(vaccineRecord);
                }
            }
        }
        return vaccines;
    }

    @NotNull
    @Override
    public PlayerData getPlayerData(@NotNull Connection connection, @Nonnull UUID playerUUID) throws SQLException {
        Collection<SymptomHolderData> diseases = getDiseases(connection, playerUUID);
        Collection<SymptomHolderData> treatments = getTreatments(connection, playerUUID);
        Set<VaccineRecord> vaccineRecords = getVaccines(connection, playerUUID);
        return new PlayerData(playerUUID, diseases, treatments, vaccineRecords);
    }

    @Override
    public void deletePlayerData(@NotNull Connection connection, @NotNull UUID playerUUID) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerUUID);
        try (PreparedStatement statementDeletePlayerDisease = connection.prepareStatement(DELETE_PLAYER_DISEASE);
             PreparedStatement statementDeletePlayerTreatment = connection.prepareStatement(DELETE_PLAYER_TREATMENT);
             PreparedStatement statementDeletePlayerVaccineRecords = connection.prepareStatement(DELETE_VACCINE_RECORD)) {
            statementDeletePlayerDisease.setBytes(1, playerUuidBytes);
            statementDeletePlayerDisease.executeUpdate();
            statementDeletePlayerTreatment.setBytes(1, playerUuidBytes);
            statementDeletePlayerTreatment.executeUpdate();
            statementDeletePlayerVaccineRecords.setBytes(1, playerUuidBytes);
            statementDeletePlayerVaccineRecords.executeUpdate();
        }
    }

    private void deletePlayerData(@Nonnull Connection connection,
                                  @Nonnull Collection<PlayerData> players) throws SQLException {
        for (PlayerData playerData : players) {
            deletePlayerData(connection, playerData.uuid());
        }
    }

    private void savePlayerDiseases(@Nonnull Connection connection,
                                    @Nonnull PlayerData playerData) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PLAYER_DISEASE)) {
            statement.setBytes(1, playerUuidBytes);
            for (SymptomHolderData symptomHolderData : playerData.diseaseData().values()) {
                statement.setString(2, symptomHolderData.modelId());
                for (String symptomId : symptomHolderData.symptoms()) {
                    statement.setString(3, symptomId);
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        }
    }

    private void savePlayerTreatments(@Nonnull Connection connection,
                                      @Nonnull PlayerData playerData) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PLAYER_TREATMENT)) {
            statement.setBytes(1, playerUuidBytes);
            for (SymptomHolderData symptomHolderData : playerData.treatmentData().values()) {
                statement.setString(2, symptomHolderData.modelId());
                for (String symptomId : symptomHolderData.symptoms()) {
                    statement.setString(3, symptomId);
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        }
    }

    private void savePlayerVaccines(@Nonnull Connection connection,
                                    @Nonnull PlayerData playerData) throws SQLException {
        byte[] playerUuidBytes = DatabaseUtil.getBytes(playerData.uuid());
        try (PreparedStatement statement = connection.prepareStatement(INSERT_VACCINE_RECORD)) {
            for (VaccineRecord vaccineRecord : playerData.vaccines().values()) {
                String vaccineId = vaccineRecord.vaccineId();
                Timestamp timestamp = Timestamp.from(vaccineRecord.protectionExpiry());
                statement.setBytes(1, playerUuidBytes);
                statement.setString(2, vaccineId);
                statement.setTimestamp(3, timestamp);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public void savePlayerData(@NotNull Connection connection, @NotNull PlayerData playerData) throws SQLException {
        deletePlayerData(connection, playerData.uuid());
        savePlayerDiseases(connection, playerData);
        savePlayerTreatments(connection, playerData);
        savePlayerVaccines(connection, playerData);
    }

    @Override
    public void savePlayerData(@NotNull Connection connection,
                               @NotNull Collection<PlayerData> playerDatas) throws SQLException {
        deletePlayerData(connection, playerDatas);
        for (PlayerData playerData : playerDatas) {
            savePlayerData(connection, playerData);
        }
    }

    @Override
    public void initializeSchema(@NotNull Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS DISEASE (
                        disease_id TEXT NOT NULL PRIMARY KEY
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS SYMPTOM (
                        symptom_id TEXT NOT NULL PRIMARY KEY
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS TREATMENT (
                        treatment_id TEXT NOT NULL PRIMARY KEY
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS VACCINE (
                        vaccine_id TEXT NOT NULL PRIMARY KEY
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS VACCINATION_RECORD (
                        vaccination_record_id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        player_uuid BLOB NOT NULL,
                        vaccine_id TEXT NOT NULL,
                        vaccine_expiry_date TEXT NOT NULL,
                        UNIQUE (player_uuid, vaccine_id, vaccine_expiry_date),
                        FOREIGN KEY (vaccine_id) REFERENCES VACCINE(vaccine_id) ON DELETE CASCADE
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS PLAYER_DISEASE_LOOKUP (
                        player_uuid BLOB NOT NULL,
                        disease_id TEXT NOT NULL,
                        symptom_id TEXT NOT NULL,
                        PRIMARY KEY (player_uuid, disease_id, symptom_id),
                        FOREIGN KEY (disease_id) REFERENCES DISEASE(disease_id) ON DELETE CASCADE,
                        FOREIGN KEY (symptom_id) REFERENCES SYMPTOM(symptom_id) ON DELETE CASCADE
                    );
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS PLAYER_TREATMENT_LOOKUP (
                        player_uuid BLOB NOT NULL,
                        treatment_id TEXT NOT NULL,
                        symptom_id TEXT NOT NULL,
                        PRIMARY KEY (player_uuid, treatment_id, symptom_id),
                        FOREIGN KEY (treatment_id) REFERENCES TREATMENT(treatment_id) ON DELETE CASCADE,
                        FOREIGN KEY (symptom_id) REFERENCES SYMPTOM(symptom_id) ON DELETE CASCADE
                    );
                    """);
        }
    }
}
