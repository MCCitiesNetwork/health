package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;

import java.util.List;
import java.util.UUID;

public interface SqlitePlayerDiseaseMapper extends PlayerDiseaseMapper {

    @Override
    @Select("""
            SELECT playerUuid, diseaseId, symptomId
            FROM PlayerDisease
            WHERE playerUuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "playerUuid", javaType = UUID.class),
            @Arg(column = "diseaseId", javaType = String.class),
            @Arg(column = "symptomId", javaType = String.class)
    })
    @NotNull
    List<PlayerDiseaseRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PlayerDisease
                (playerUuid, diseaseId, symptomId)
            VALUES (#{playerUuid}, #{diseaseId}, #{symptomId})
            """)
    void insert(@NotNull PlayerDiseaseRow row);

    @Override
    @Delete("DELETE FROM PlayerDisease WHERE playerUuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
