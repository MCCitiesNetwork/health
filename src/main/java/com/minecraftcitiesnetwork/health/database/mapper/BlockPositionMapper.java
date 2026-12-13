package com.minecraftcitiesnetwork.health.database.mapper;

import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.DatabaseBlockPosition;

import java.util.List;

public interface BlockPositionMapper {

    @NotNull
    List<DatabaseBlockPosition> selectAll();

    void insert(@NotNull DatabaseBlockPosition position);

    void delete(@NotNull DatabaseBlockPosition position);
}
