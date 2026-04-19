package tr.zeltuv.democracy.database.sqlite;

import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.DatabaseSchema;

public abstract class SqliteSchema implements DatabaseSchema {

    @NotNull
    @Override
    public String driverClassName() {
        return "org.sqlite.JDBC";
    }

    @NotNull
    @Override
    public String formatJdbcUrl(@NotNull String url) {
        if (url.startsWith("jdbc:sqlite:")) {
            return url;
        }
        return "jdbc:sqlite:" + url;
    }
}
