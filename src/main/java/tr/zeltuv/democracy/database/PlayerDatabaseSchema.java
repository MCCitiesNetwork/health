package tr.zeltuv.democracy.database;

import tr.zeltuv.democracy.cache.PlayerData;
import tr.zeltuv.democracy.disease.Disease;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;

public interface PlayerDatabaseSchema extends DatabaseSchema {

    void updateDiseases(@Nonnull Collection<Disease> diseases);

    @Nonnull
    PlayerData getPlayerData(@Nonnull Connection connection) throws SQLException;

    void savePlayerData(@Nonnull Connection connection, @Nonnull PlayerData playerData) throws SQLException;


}
