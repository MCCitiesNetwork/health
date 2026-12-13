package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;

import java.util.List;
import java.util.UUID;

public interface SqlitePlayerTreatmentMapper extends PlayerTreatmentMapper {

    @Override
    @Select("""
            SELECT playerUuid, treatmentId, symptomId
            FROM PlayerTreatment
            WHERE playerUuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "playerUuid", javaType = UUID.class),
            @Arg(column = "treatmentId", javaType = String.class),
            @Arg(column = "symptomId", javaType = String.class)
    })
    @NotNull
    List<PlayerTreatmentRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PlayerTreatment
                (playerUuid, treatmentId, symptomId)
            VALUES (#{playerUuid}, #{treatmentId}, #{symptomId})
            """)
    void insert(@NotNull PlayerTreatmentRow row);

    @Override
    @Delete("DELETE FROM PlayerTreatment WHERE playerUuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
