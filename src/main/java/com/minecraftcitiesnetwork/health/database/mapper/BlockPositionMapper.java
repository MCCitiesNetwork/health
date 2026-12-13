package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;

import java.util.List;
import java.util.UUID;

public interface BlockPositionMapper {

    @NotNull
    List<DatabaseBlockPosition> selectByWorld(@Param("worldId") @NotNull UUID worldId);

    void insert(@NotNull DatabaseBlockPosition position);

    void delete(@NotNull DatabaseBlockPosition position);
}
