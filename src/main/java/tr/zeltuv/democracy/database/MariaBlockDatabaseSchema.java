package tr.zeltuv.democracy.database;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class MariaBlockDatabaseSchema extends MariaSchema implements BlockDatabaseSchema {

    private static final String CREATE_BLOCK_POSITION_TABLE = """
            CREATE TABLE BLOCK_POSITION (
                block_pos_world BINARY(16) NOT NULL,
                block_pos_x INTEGER NOT NULL,
                block_pos_y INTEGER NOT NULL,
                block_pos_z INTEGER NOT NULL,
                );
            """;

    private static final String CREATE_BLOCK_POSITION_CONSTRAINTS = """
            ALTER TABLE BLOCK_POSITION ADD CONSTRAINT block_pos_pk PRIMARY KEY(block_pos_world, block_pos_x, block_pos_y, block_pos_z);
            """;

    private static final String SELECT_ALL_BLOCK_POSITIONS_FOR_WORLD = """
            SELECT
                block_pos_x,
                block_pos_y,
                block_pos_z
            FROM BLOCK_POSITION
            WHERE
                block_pos_world = ?;
            """;

    private static final String INSERT_BLOCK_POSITION = """
            INSERT INTO BLOCK_POSITION
            VALUES(?, ?, ?, ?);
            """;

    private static final String DELETE_BLOCK_POSITION = """
            DELETE FROM BLOCK_POSITION
            WHERE (
                    block_pos_world = ? AND block_pos_x = ? AND block_pos_y = ? AND block_pos_z = ?
                );
            """;

    @NotNull
    @Override
    public List<DatabaseBlockPosition> getAllPositions(@NotNull Connection connection,
                                                       @NotNull UUID world) throws SQLException {
        List<DatabaseBlockPosition> positions = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_BLOCK_POSITIONS_FOR_WORLD)) {
            statement.setBytes(1, DatabaseUtil.getBytes(world));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    positions.add(readBlockPos(world, resultSet));
                }
            }
        }
        return positions;
    }

    @Override
    public void insertPositions(@NotNull Connection connection,
                                @NotNull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_BLOCK_POSITION)) {
            for (DatabaseBlockPosition position : positions) {
                statement.setBytes(1, DatabaseUtil.getBytes(position.worldUID()));
                statement.setInt(2, position.x());
                statement.setInt(3, position.y());
                statement.setInt(4, position.z());
                statement.addBatch();
            }
            statement.executeUpdate();
        }
    }

    @Override
    public void removePositions(@NotNull Connection connection,
                                @NotNull Collection<DatabaseBlockPosition> positions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_BLOCK_POSITION)) {
            for (DatabaseBlockPosition position : positions) {
                statement.setBytes(1, DatabaseUtil.getBytes(position.worldUID()));
                statement.setInt(2, position.x());
                statement.setInt(3, position.y());
                statement.setInt(4, position.z());
                statement.addBatch();
            }
            statement.executeUpdate();
        }
    }

    @Override
    public void initializeSchema(@NotNull Connection connection) throws SQLException {
        try (PreparedStatement statementCreateTable = connection.prepareStatement(CREATE_BLOCK_POSITION_TABLE);
             PreparedStatement statementAddConstraints = connection.prepareStatement(CREATE_BLOCK_POSITION_CONSTRAINTS)) {
            statementCreateTable.execute();
            statementAddConstraints.execute();
        }
    }

    private @Nonnull DatabaseBlockPosition readBlockPos(@Nonnull UUID world,
                                                        @Nonnull ResultSet resultSet) throws SQLException {
        int x = resultSet.getInt(1);
        int y = resultSet.getInt(2);
        int z = resultSet.getInt(3);
        return new DatabaseBlockPosition(world, x, y, z);
    }
}
