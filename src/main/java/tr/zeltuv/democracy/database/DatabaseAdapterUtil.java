package tr.zeltuv.democracy.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseAdapterUtil {

    private DatabaseAdapterUtil() {
    }

    @Nonnull
    public static HikariDataSource initDataSource(
            @Nonnull String jdbcUrl,
            @Nonnull DatabaseSchema schema
    ) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setAutoCommit(false);
        config.setJdbcUrl(schema.formatJdbcUrl(jdbcUrl));
        config.setDriverClassName(schema.driverClassName());
        config.setConnectionInitSql("PRAGMA foreign_keys = ON; PRAGMA journal_mode = WAL;");
        HikariDataSource dataSource = new HikariDataSource(config);
        try (Connection connection = dataSource.getConnection()) {
            schema.initializeSchema(connection);
            connection.commit();
        }
        return dataSource;
    }


}
