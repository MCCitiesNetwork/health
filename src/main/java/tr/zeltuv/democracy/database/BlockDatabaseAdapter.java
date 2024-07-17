package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariDataSource;
import tr.zeltuv.democracy.DatabaseSettings;

import javax.annotation.Nonnull;
import java.io.Closeable;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class BlockDatabaseAdapter implements Closeable {

    private final DatabaseSettings databaseSettings;
    private final BlockDatabaseSchema schema;
    private HikariDataSource dataSource;

    public BlockDatabaseAdapter(@Nonnull DatabaseSettings databaseSettings) {
        this.databaseSettings = databaseSettings;
        this.schema = new MariaBlockDatabaseSchema();
    }

    public void init() throws SQLException {
        this.dataSource = DatabaseAdapterUtil.initDataSource(this.databaseSettings, this.schema);
    }

    @Override
    public void close() throws IOException {
        this.dataSource.close();
    }

    @Nonnull
    public List<DatabaseBlockPosition> getAllPositions(@Nonnull UUID world) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            return this.schema.getAllPositions(connection, world);
        }
    }

    public void insertBlockPositions(@Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.insertPositions(connection, positions);
        }
    }

    public void removeBlockPositions(@Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            this.schema.removePositions(connection, positions);
        }
    }
}
