package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.DiseaseMapper;

import java.util.List;

public interface SqliteDiseaseMapper extends DiseaseMapper {

    @Override
    @Select("SELECT disease_id FROM DISEASE")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO DISEASE(disease_id) VALUES(#{diseaseId})")
    void insert(@Param("diseaseId") @NotNull String diseaseId);

    @Override
    @Delete("DELETE FROM DISEASE WHERE disease_id = #{diseaseId}")
    void deleteById(@Param("diseaseId") @NotNull String diseaseId);
}
