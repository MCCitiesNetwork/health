package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;

public interface DatabaseSchema {

    @Nonnull
    String driverClassName();

    @Nonnull
    String formatJdbcUrl(@Nonnull String url);

    void initializeSchema(@Nonnull Connection connection) throws SQLException;

}
