package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SqliteVaccinationRecordMapper extends VaccinationRecordMapper {

    @Override
    @Select("""
            SELECT player_uuid, vaccine_id, vaccine_expiry_date
            FROM VACCINATION_RECORD
            WHERE player_uuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "player_uuid", javaType = UUID.class),
            @Arg(column = "vaccine_id", javaType = String.class),
            @Arg(column = "vaccine_expiry_date", javaType = Instant.class)
    })
    @NotNull
    List<VaccinationRecordRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO VACCINATION_RECORD
                (player_uuid, vaccine_id, vaccine_expiry_date)
            VALUES (#{playerUuid}, #{vaccineId}, #{vaccineExpiryDate})
            """)
    void insert(@NotNull VaccinationRecordRow row);

    @Override
    @Delete("DELETE FROM VACCINATION_RECORD WHERE player_uuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
