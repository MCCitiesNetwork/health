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
            SELECT player_uuid, treatment_id, symptom_id
            FROM PLAYER_TREATMENT_LOOKUP
            WHERE player_uuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "player_uuid", javaType = UUID.class),
            @Arg(column = "treatment_id", javaType = String.class),
            @Arg(column = "symptom_id", javaType = String.class)
    })
    @NotNull
    List<PlayerTreatmentRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO PLAYER_TREATMENT_LOOKUP
                (player_uuid, treatment_id, symptom_id)
            VALUES (#{playerUuid}, #{treatmentId}, #{symptomId})
            """)
    void insert(@NotNull PlayerTreatmentRow row);

    @Override
    @Delete("DELETE FROM PLAYER_TREATMENT_LOOKUP WHERE player_uuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
