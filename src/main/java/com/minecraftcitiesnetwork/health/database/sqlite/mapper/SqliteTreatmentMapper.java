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
    @Select("SELECT treatment_id FROM TREATMENT")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO TREATMENT(treatment_id) VALUES(#{treatmentId})")
    void insert(@Param("treatmentId") @NotNull String treatmentId);

    @Override
    @Delete("DELETE FROM TREATMENT WHERE treatment_id = #{treatmentId}")
    void deleteById(@Param("treatmentId") @NotNull String treatmentId);
}
