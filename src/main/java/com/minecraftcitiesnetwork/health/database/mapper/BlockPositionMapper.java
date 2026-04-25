package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.entity.BlockPositionEntity;

import java.util.List;
import java.util.UUID;

public interface BlockPositionMapper {

    @NotNull
    List<BlockPositionEntity> selectByWorld(@Param("worldId") @NotNull UUID worldId);

    void insert(@NotNull BlockPositionEntity entity);

    void delete(@NotNull BlockPositionEntity entity);
}
