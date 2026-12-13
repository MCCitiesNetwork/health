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
    @Select("SELECT vaccineId FROM Vaccine")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO Vaccine(vaccineId) VALUES(#{vaccineId})")
    void insert(@Param("vaccineId") @NotNull String vaccineId);

    @Override
    @Delete("DELETE FROM Vaccine WHERE vaccineId = #{vaccineId}")
    void deleteById(@Param("vaccineId") @NotNull String vaccineId);
}
