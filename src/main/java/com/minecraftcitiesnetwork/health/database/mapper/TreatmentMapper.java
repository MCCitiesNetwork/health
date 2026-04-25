package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface TreatmentMapper {

    @NotNull
    List<String> selectAllIds();

    void insert(@Param("treatmentId") @NotNull String treatmentId);

    void deleteById(@Param("treatmentId") @NotNull String treatmentId);
}
