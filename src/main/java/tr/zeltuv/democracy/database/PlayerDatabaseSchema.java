package tr.zeltuv.democracy.database;

import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.disease.Disease;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.UUID;

public interface PlayerDatabaseSchema extends DatabaseSchema {

    void updateDiseases(@Nonnull Connection connection, @Nonnull Collection<Disease> diseases) throws SQLException;

    void updateVaccines(@Nonnull Connection connection, @Nonnull Collection<Vaccine> vaccines) throws SQLException;

    void updateSymptoms(@Nonnull Connection connection, @Nonnull Collection<Symptom> symptoms) throws SQLException;

    void updateTreatments(@Nonnull Connection connection, @Nonnull Collection<Treatment> treatments) throws SQLException;

    @Nonnull
    PlayerData getPlayerData(@Nonnull Connection connection, @Nonnull UUID playerUUID) throws SQLException;

    void savePlayerData(@Nonnull Connection connection, @Nonnull PlayerData playerData) throws SQLException;

    void savePlayerData(@Nonnull Connection connection, @Nonnull Collection<PlayerData> playerDatas) throws SQLException;

    void deletePlayerData(@Nonnull Connection connection, @Nonnull UUID playerUUID) throws SQLException;

}
