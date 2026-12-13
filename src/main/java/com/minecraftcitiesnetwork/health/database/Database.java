package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;

import java.io.Closeable;

public interface Database extends Closeable {

    @NotNull
    SqlSessionWrapper openSession();

    @Override
    void close();
}
