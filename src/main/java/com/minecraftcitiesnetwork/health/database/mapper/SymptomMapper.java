package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SymptomMapper {

    @NotNull
    List<String> selectAllIds();

    void insert(@Param("symptomId") @NotNull String symptomId);

    void deleteById(@Param("symptomId") @NotNull String symptomId);
}
