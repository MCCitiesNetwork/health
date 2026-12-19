package com.minecraftcitiesnetwork.health.database.sqlite.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;

import java.util.List;

public interface SqliteDiseaseMapper extends ModelIdMapper {

    @Override
    @Select("SELECT diseaseId FROM Disease")
    @NotNull
    List<String> selectAllIds();

    @Override
    @Insert("INSERT INTO Disease(diseaseId) VALUES(#{id})")
    void insert(@Param("id") @NotNull String id);

    @Override
    @Delete("DELETE FROM Disease WHERE diseaseId = #{id}")
    void deleteById(@Param("id") @NotNull String id);
}
