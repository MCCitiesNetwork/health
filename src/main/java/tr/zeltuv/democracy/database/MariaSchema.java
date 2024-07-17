package tr.zeltuv.democracy.database;

import org.jetbrains.annotations.NotNull;

public abstract class MariaSchema implements DatabaseSchema {


    @NotNull
    @Override
    public String driverClassName() {
        return "org.mariadb.jdbc.Driver";
    }

    @NotNull
    @Override
    public String formatJdbcUrl(@NotNull String url) {
        return "jdbc:mariadb://" + url;
    }

}
