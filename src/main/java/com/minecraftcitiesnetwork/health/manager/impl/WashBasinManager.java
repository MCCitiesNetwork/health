package com.minecraftcitiesnetwork.health.manager.impl;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.listener.WashBasinListener;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.IManager;

import java.util.concurrent.Executor;


public class WashBasinManager implements IManager {

    private final PlayerManager playerManager;
    private final Executor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final BlockDatabaseAdapter databaseAdapter;
    private final MessageContainer messageContainer;
    private WashBasinController controller;

    public WashBasinManager(@NotNull Executor databaseExecutor,
                            @NotNull Executor mainThreadExecutor,
                            @NotNull BlockDatabaseAdapter databaseAdapter,
                            @NotNull PlayerManager playerManager,
                            @NotNull MessageContainer messageContainer) {
        this.databaseExecutor = databaseExecutor;
        this.mainThreadExecutor = mainThreadExecutor;
        this.databaseAdapter = databaseAdapter;
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public void load(Plugin plugin) {
        this.controller = new WashBasinController(plugin, this.databaseExecutor, this.mainThreadExecutor,
                this.databaseAdapter);
        this.controller.loadFromDatabase();
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(
                new WashBasinListener(this.controller, this.playerManager, this.messageContainer), plugin);
    }

    @Override
    public void unload() {
    }

    @NotNull
    public WashBasinController washBasinController() {
        if (this.controller == null) {
            throw new IllegalStateException("WashBasinManager not yet loaded!");
        }
        return this.controller;
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        this.controller.reload();
    }
}
