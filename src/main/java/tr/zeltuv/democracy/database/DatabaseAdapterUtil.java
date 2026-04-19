package tr.zeltuv.democracy.database;

import org.apache.ibatis.datasource.pooled.PooledDataSource;

import javax.annotation.Nonnull;
import java.util.Properties;

public class DatabaseAdapterUtil {

    private DatabaseAdapterUtil() {
    }

    @Nonnull
    public static PooledDataSource initDataSource(
            @Nonnull String jdbcUrl,
            @Nonnull DatabaseSchema schema
    ) {
        Properties props = new Properties();
        // xerial sqlite-jdbc applies these as PRAGMAs on every new connection.
        props.setProperty("foreign_keys", "on");
        props.setProperty("journal_mode", "WAL");
        PooledDataSource dataSource = new PooledDataSource(
                schema.driverClassName(),
                schema.formatJdbcUrl(jdbcUrl),
                props
        );
        dataSource.setDefaultAutoCommit(false);
        return dataSource;
    }


}
