package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.BlockPositionEntity;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;

import java.util.List;
import java.util.UUID;

public interface SqliteBlockPositionMapper extends BlockPositionMapper {

    @Override
    @Select("""
            SELECT block_pos_world, block_pos_x, block_pos_y, block_pos_z
            FROM BLOCK_POSITION
            WHERE block_pos_world = #{worldId}
            """)
    @ConstructorArgs({
            @Arg(column = "block_pos_world", javaType = UUID.class),
            @Arg(column = "block_pos_x", javaType = int.class),
            @Arg(column = "block_pos_y", javaType = int.class),
            @Arg(column = "block_pos_z", javaType = int.class)
    })
    @NotNull
    List<BlockPositionEntity> selectByWorld(@Param("worldId") @NotNull UUID worldId);

    @Override
    @Insert("""
            INSERT OR IGNORE INTO BLOCK_POSITION
                (block_pos_world, block_pos_x, block_pos_y, block_pos_z)
            VALUES (#{worldId}, #{x}, #{y}, #{z})
            """)
    void insert(@NotNull BlockPositionEntity entity);

    @Override
    @Delete("""
            DELETE FROM BLOCK_POSITION
            WHERE block_pos_world = #{worldId}
              AND block_pos_x = #{x}
              AND block_pos_y = #{y}
              AND block_pos_z = #{z}
            """)
    void delete(@NotNull BlockPositionEntity entity);
}
