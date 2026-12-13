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
            SELECT playerUuid, vaccineId, vaccineExpiryDate
            FROM VaccinationRecord
            WHERE playerUuid = #{playerUuid}
            """)
    @ConstructorArgs({
            @Arg(column = "playerUuid", javaType = UUID.class),
            @Arg(column = "vaccineId", javaType = String.class),
            @Arg(column = "vaccineExpiryDate", javaType = Instant.class)
    })
    @NotNull
    List<VaccinationRecordRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    @Override
    @Insert("""
            INSERT INTO VaccinationRecord
                (playerUuid, vaccineId, vaccineExpiryDate)
            VALUES (#{playerUuid}, #{vaccineId}, #{vaccineExpiryDate})
            """)
    void insert(@NotNull VaccinationRecordRow row);

    @Override
    @Delete("DELETE FROM VaccinationRecord WHERE playerUuid = #{playerUuid}")
    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
