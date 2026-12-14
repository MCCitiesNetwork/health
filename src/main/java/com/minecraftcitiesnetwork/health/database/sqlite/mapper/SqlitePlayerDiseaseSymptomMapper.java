package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseSymptomRow;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseSymptomMapper;

import java.util.List;
import java.util.UUID;

public interface SqlitePlayerDiseaseSymptomMapper extends PlayerDiseaseSymptomMapper {

    @Override
    @Select("""
            SELECT playerUuid, diseaseId, symptomId
            FROM PlayerDiseaseSymptom
            WHERE playerUuid = #{playerUuid}
            """)
    @NotNull
    List<PlayerDiseaseSymptomRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PlayerDiseaseSymptom
                (playerUuid, diseaseId, symptomId)
            VALUES (#{playerUuid}, #{diseaseId}, #{symptomId})
            """)
    void insert(@NotNull PlayerDiseaseSymptomRow row);

    @Override
    @Delete("DELETE FROM PlayerDiseaseSymptom WHERE playerUuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
