package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariDataSource;
import tr.zeltuv.democracy.DatabaseSettings;

import javax.annotation.Nonnull;
import java.io.Closeable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class BlockDatabaseAdapter implements Closeable {

    private final BlockDatabaseSchema schema = new MariaBlockDatabaseSchema();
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

    @Nonnull
    public List<DatabaseBlockPosition> getAllPositions(@Nonnull UUID world) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            var ret = this.schema.getAllPositions(connection, world);
            connection.commit();
            return ret;
        }
    }

    public void insertBlockPositions(@Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.insertPositions(connection, positions);
            connection.commit();
        }
    }

    public void removeBlockPositions(@Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.removePositions(connection, positions);
            connection.commit();
        }
    }
}
