package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerBloodstreamRow;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;

import java.util.List;
import java.util.UUID;

public interface SqlitePlayerBloodstreamMapper extends PlayerBloodstreamMapper {

    @Override
    @Select("""
            SELECT player_uuid, treatment_id, internal_amount
            FROM PLAYER_BLOODSTREAM
            WHERE player_uuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "player_uuid", javaType = UUID.class),
            @Arg(column = "treatment_id", javaType = String.class),
            @Arg(column = "internal_amount", javaType = int.class)
    })
    @NotNull
    List<PlayerBloodstreamRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PLAYER_BLOODSTREAM
                (player_uuid, treatment_id, internal_amount)
            VALUES (#{playerUuid}, #{treatmentId}, #{internalAmount})
            """)
    void insert(@NotNull PlayerBloodstreamRow row);

    @Override
    @Delete("DELETE FROM PLAYER_BLOODSTREAM WHERE player_uuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
