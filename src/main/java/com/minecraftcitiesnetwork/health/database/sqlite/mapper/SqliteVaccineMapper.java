package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.VaccineMapper;

import java.util.List;

public interface SqliteVaccineMapper extends VaccineMapper {

    @Override
    @Select("SELECT vaccine_id FROM VACCINE")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO VACCINE(vaccine_id) VALUES(#{vaccineId})")
    void insert(@Param("vaccineId") @NotNull String vaccineId);

    @Override
    @Delete("DELETE FROM VACCINE WHERE vaccine_id = #{vaccineId}")
    void deleteById(@Param("vaccineId") @NotNull String vaccineId);
}
