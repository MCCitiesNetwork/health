package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.manager.IManager;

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
