package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;

import java.util.List;
import java.util.UUID;

public interface PlayerDiseaseMapper {

    @NotNull
    List<PlayerDiseaseRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull PlayerDiseaseRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
