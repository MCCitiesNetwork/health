package com.minecraftcitiesnetwork.health.database;

import org.apache.ibatis.session.ExecutorType;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;

public interface Database extends Closeable {

    @NotNull
    SqlSessionWrapper openSession();

    @NotNull
    SqlSessionWrapper openSession(boolean autoCommit);

    @NotNull
    SqlSessionWrapper openSession(@NotNull ExecutorType executorType, boolean autoCommit);

    @Override
    void close();
}
