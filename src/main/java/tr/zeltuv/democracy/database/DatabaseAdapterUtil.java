package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import tr.zeltuv.democracy.DatabaseSettings;

import javax.annotation.Nonnull;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseAdapterUtil {

    private DatabaseAdapterUtil() {
    }

    @Nonnull
    public static HikariDataSource initDataSource(
            @Nonnull DatabaseSettings settings,
            @Nonnull DatabaseSchema schema
    ) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setAutoCommit(false);
        config.setJdbcUrl(schema.formatJdbcUrl(settings.url()));
        config.setDriverClassName(schema.driverClassName());
        if (settings.requireAuth()) {
            config.setUsername(settings.username());
            config.setPassword(settings.password());
        }
        config.addDataSourceProperty("prepStmtCacheSize", 250);
        config.addDataSourceProperty("prepStmtCacheSqlLimit", 2048);
        config.addDataSourceProperty("cachePrepStmts", true);
        config.addDataSourceProperty("useServerPrepStmts", true);
        HikariDataSource dataSource = new HikariDataSource(config);
        if (settings.initializeSchema()) {
            try (Connection connection = dataSource.getConnection()) {
                schema.initializeSchema(connection);
                connection.commit();
            }
        }
        return dataSource;
    }


}
