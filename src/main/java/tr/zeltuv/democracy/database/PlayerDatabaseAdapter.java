package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariDataSource;
import tr.zeltuv.democracy.DatabaseSettings;
import tr.zeltuv.democracy.disease.Disease;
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
        this.dataSource.close();
    }

    public void reload(@Nonnull DatabaseSettings settings) throws SQLException {
        close();
        init(settings);
    }

    public void updateVaccines(@Nonnull Collection<Vaccine> vaccines) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.updateVaccines(connection, vaccines);
        }
    }

    public void updateDiseases(@Nonnull Collection<Disease> diseases) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.updateDiseases(connection, diseases);
        }
    }

    @Nonnull
    public PlayerData getPlayerData(@Nonnull UUID playerUUID) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            return this.schema.getPlayerData(connection, playerUUID);
        }
    }

    public void savePlayerData(@Nonnull PlayerData playerData) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.savePlayerData(connection, playerData);
        }
    }

    public void savePlayerData(@Nonnull Collection<PlayerData> playerDatas) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.savePlayerData(connection, playerDatas);
        }
    }

    public void removePlayerData(@Nonnull UUID player) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.deletePlayerData(connection, player);
        }
    }
}
