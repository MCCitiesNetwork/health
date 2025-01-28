package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariDataSource;
import tr.zeltuv.democracy.DatabaseSettings;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Vaccine;

import javax.annotation.Nonnull;
import java.io.Closeable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.UUID;

public class PlayerDatabaseAdapter implements Closeable {

    private final PlayerDatabaseSchema schema = new MariaPlayerDatabaseSchema();
    private HikariDataSource dataSource;

    public void init(@Nonnull DatabaseSettings databaseSettings) throws SQLException {
        this.dataSource = DatabaseAdapterUtil.initDataSource(databaseSettings, this.schema);
    }

    @Override
    public void close() {
        if (this.dataSource != null) {
            this.dataSource.close();
        }
    }

    public void reload(@Nonnull DatabaseSettings settings) throws SQLException {
        close();
        init(settings);
    }

    public void updateVaccines(@Nonnull Collection<Vaccine> vaccines) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.updateVaccines(connection, vaccines);
            connection.commit();
        }
    }

    public void updateDiseases(@Nonnull Collection<Disease> diseases) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.updateDiseases(connection, diseases);
            connection.commit();
        }
    }

    public void updateSymptoms(@Nonnull Collection<Symptom> symptoms) throws SQLException{
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.updateSymptoms(connection, symptoms);
            connection.commit();
        }
    }

    @Nonnull
    public PlayerData getPlayerData(@Nonnull UUID playerUUID) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            var ret = this.schema.getPlayerData(connection, playerUUID);
            connection.commit();
            return ret;
        }
    }

    public void savePlayerData(@Nonnull PlayerData playerData) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.savePlayerData(connection, playerData);
            connection.commit();
        }
    }

    public void savePlayerData(@Nonnull Collection<PlayerData> playerDatas) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.savePlayerData(connection, playerDatas);
            connection.commit();
        }
    }

    public void removePlayerData(@Nonnull UUID player) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.deletePlayerData(connection, player);
            connection.commit();
        }
    }
}
