package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;

import java.util.List;

public interface SqliteBlockPositionMapper extends BlockPositionMapper {

    @Override
    @Select("""
            SELECT blockPosWorld, blockPosX, blockPosY, blockPosZ
            FROM BlockPosition
            """)
    @NotNull
    List<DatabaseBlockPosition> selectAll();

    @Override
    @Insert("""
            INSERT OR IGNORE INTO BlockPosition
                (blockPosWorld, blockPosX, blockPosY, blockPosZ)
            VALUES (#{worldUID}, #{x}, #{y}, #{z})
            """)
    void insert(@NotNull DatabaseBlockPosition position);

    @Override
    @Delete("""
            DELETE FROM BlockPosition
            WHERE blockPosWorld = #{worldUID}
              AND blockPosX = #{x}
              AND blockPosY = #{y}
              AND blockPosZ = #{z}
            """)
    void delete(@NotNull DatabaseBlockPosition position);
}
