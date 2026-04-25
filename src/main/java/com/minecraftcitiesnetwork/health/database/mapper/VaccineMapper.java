package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface VaccineMapper {

    @NotNull
    List<String> selectAllIds();

    void insert(@Param("vaccineId") @NotNull String vaccineId);

    void deleteById(@Param("vaccineId") @NotNull String vaccineId);
}
