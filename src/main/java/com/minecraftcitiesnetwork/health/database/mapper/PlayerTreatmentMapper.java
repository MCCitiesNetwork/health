package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;

import java.util.List;
import java.util.UUID;

public interface PlayerTreatmentMapper {

    @NotNull
    List<PlayerTreatmentRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull PlayerTreatmentRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
