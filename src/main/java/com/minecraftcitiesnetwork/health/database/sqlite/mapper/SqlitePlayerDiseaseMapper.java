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
            SELECT player_uuid, disease_id, symptom_id
            FROM PLAYER_DISEASE_LOOKUP
            WHERE player_uuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "player_uuid", javaType = UUID.class),
            @Arg(column = "disease_id", javaType = String.class),
            @Arg(column = "symptom_id", javaType = String.class)
    })
    @NotNull
    List<PlayerDiseaseRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PLAYER_DISEASE_LOOKUP
                (player_uuid, disease_id, symptom_id)
            VALUES (#{playerUuid}, #{diseaseId}, #{symptomId})
            """)
    void insert(@NotNull PlayerDiseaseRow row);

    @Override
    @Delete("DELETE FROM PLAYER_DISEASE_LOOKUP WHERE player_uuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
