package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.SymptomMapper;

import java.util.List;

public interface SqliteSymptomMapper extends SymptomMapper {

    @Override
    @Select("SELECT symptom_id FROM SYMPTOM")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO SYMPTOM(symptom_id) VALUES(#{symptomId})")
    void insert(@Param("symptomId") @NotNull String symptomId);

    @Override
    @Delete("DELETE FROM SYMPTOM WHERE symptom_id = #{symptomId}")
    void deleteById(@Param("symptomId") @NotNull String symptomId);
}
