package tr.zeltuv.democracy.database;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import tr.zeltuv.democracy.database.sqlite.SqliteBlockDatabaseSchema;

import javax.annotation.Nonnull;
import java.io.Closeable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class BlockDatabaseAdapter implements Closeable {

    private final BlockDatabaseSchema schema = new SqliteBlockDatabaseSchema();
    private PooledDataSource dataSource;

    public void init(@Nonnull String jdbcUrl) throws SQLException {
        this.dataSource = DatabaseAdapterUtil.initDataSource(jdbcUrl, this.schema);
    }

    @Override
    public void close() {
        if (this.dataSource != null) {
            this.dataSource.forceCloseAll();
        }
    }

    public void reload(@Nonnull String jdbcUrl) throws SQLException {
        close();
        init(jdbcUrl);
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
