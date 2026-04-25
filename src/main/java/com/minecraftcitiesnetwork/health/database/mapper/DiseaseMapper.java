package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface DiseaseMapper {

    @NotNull
    List<String> selectAllIds();

    void insert(@Param("diseaseId") @NotNull String diseaseId);

    void deleteById(@Param("diseaseId") @NotNull String diseaseId);
}
