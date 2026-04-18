package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.IManager;

public class ConfigurationManager implements IManager {
    @Override
    public void load(Plugin plugin) {
        for (Configuration value : Configuration.values()) {
            value.initializeConfiguration(plugin);
        }
    }

    @Override
    public void unload() {
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        for (Configuration value : Configuration.values()) {
            value.reloadConfig();
        }
    }
}

