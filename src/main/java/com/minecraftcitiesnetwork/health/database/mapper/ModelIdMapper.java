package com.minecraftcitiesnetwork.health.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** A table holding the known ids of one kind of game model. Player rows reference it. */
public interface ModelIdMapper {

    @NotNull
    List<String> selectAllIds();

    void insert(@Param("id") @NotNull String id);

    /** Also deletes every player's rows for the model. */
    void deleteById(@Param("id") @NotNull String id);
}
