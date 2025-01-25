package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface BlockDatabaseSchema extends DatabaseSchema {

    @Nonnull
    List<DatabaseBlockPosition> getAllPositions(@Nonnull Connection connection,
                                                @Nonnull UUID world) throws SQLException;

    void insertPositions(@Nonnull Connection connection,
                         @Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException;

    void removePositions(@Nonnull Connection connection,
                         @Nonnull Collection<DatabaseBlockPosition> positions) throws SQLException;

}
