package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.TreatmentMapper;

import java.util.List;

public interface SqliteTreatmentMapper extends TreatmentMapper {

    @Override
    @Select("SELECT treatmentId FROM Treatment")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO Treatment(treatmentId) VALUES(#{treatmentId})")
    void insert(@Param("treatmentId") @NotNull String treatmentId);

    @Override
    @Delete("DELETE FROM Treatment WHERE treatmentId = #{treatmentId}")
    void deleteById(@Param("treatmentId") @NotNull String treatmentId);
}
