package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseSymptomRow;

import java.util.List;
import java.util.UUID;

public interface PlayerDiseaseSymptomMapper {

    @NotNull
    List<PlayerDiseaseSymptomRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull PlayerDiseaseSymptomRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
