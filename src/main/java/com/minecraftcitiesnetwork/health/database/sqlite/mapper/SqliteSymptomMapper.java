package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;

import java.util.List;

public interface SqliteSymptomMapper extends ModelIdMapper {

    @Override
    @Select("SELECT symptomId FROM Symptom")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO Symptom(symptomId) VALUES(#{id})")
    void insert(@Param("id") @NotNull String id);

    @Override
    @Delete("DELETE FROM Symptom WHERE symptomId = #{id}")
    void deleteById(@Param("id") @NotNull String id);
}
