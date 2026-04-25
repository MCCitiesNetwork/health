package com.minecraftcitiesnetwork.health.manager.impl;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.manager.IManager;

public class ConfigurationManager implements IManager {

    private final PluginConfiguration pluginConfiguration;

    public ConfigurationManager(PluginConfiguration pluginConfiguration) {
        this.pluginConfiguration = pluginConfiguration;
    }

    @Override
    public void load(Plugin plugin) {
        this.pluginConfiguration.initialize(plugin);
    }

    @Override
    public void unload() {
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        this.pluginConfiguration.reload();
    }
}
