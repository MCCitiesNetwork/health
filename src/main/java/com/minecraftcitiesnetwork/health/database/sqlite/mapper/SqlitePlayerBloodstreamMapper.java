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
            SELECT playerUuid, treatmentId, internalAmount
            FROM PlayerBloodstream
            WHERE playerUuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "playerUuid", javaType = UUID.class),
            @Arg(column = "treatmentId", javaType = String.class),
            @Arg(column = "internalAmount", javaType = int.class)
    })
    @NotNull
    List<PlayerBloodstreamRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PlayerBloodstream
                (playerUuid, treatmentId, internalAmount)
            VALUES (#{playerUuid}, #{treatmentId}, #{internalAmount})
            """)
    void insert(@NotNull PlayerBloodstreamRow row);

    @Override
    @Delete("DELETE FROM PlayerBloodstream WHERE playerUuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
