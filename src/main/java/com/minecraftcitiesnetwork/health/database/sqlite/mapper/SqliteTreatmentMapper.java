package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;

import java.util.List;

public interface SqliteTreatmentMapper extends ModelIdMapper {

    @Override
    @Select("SELECT treatmentId FROM Treatment")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO Treatment(treatmentId) VALUES(#{id})")
    void insert(@Param("id") @NotNull String id);

    @Override
    @Delete("DELETE FROM Treatment WHERE treatmentId = #{id}")
    void deleteById(@Param("id") @NotNull String id);
}
