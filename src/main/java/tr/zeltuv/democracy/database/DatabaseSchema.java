package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;

public interface DatabaseSchema {

    @Nonnull
    String driverClassName();

    @Nonnull
    String formatJdbcUrl(@Nonnull String url);

}
