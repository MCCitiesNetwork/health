package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.Settings;
import tr.zeltuv.democracy.basin.WashBasinController;
import tr.zeltuv.democracy.database.BlockDatabaseAdapter;
import tr.zeltuv.democracy.listener.WashBasinListener;
import tr.zeltuv.democracy.manager.IManager;

import javax.annotation.Nonnull;

public class WashBasinManager implements IManager {

    private final PlayerManager playerManager;
    private final BlockDatabaseAdapter databaseAdapter;
    private WashBasinController controller;

    public WashBasinManager(@Nonnull BlockDatabaseAdapter databaseAdapter, @Nonnull PlayerManager playerManager) {
        this.databaseAdapter = databaseAdapter;
        this.playerManager = playerManager;
    }

    @Override
    public void load(Plugin plugin, Settings settings) {
        this.controller = new WashBasinController(plugin, this.databaseAdapter);
        this.controller.loadFromDatabase();
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new WashBasinListener(this.controller, this.playerManager), plugin);
    }

    @Override
    public void unload() {
    }

    @Nonnull
    public WashBasinController washBasinController() {
        if (this.controller == null) {
            throw new IllegalStateException("WashBasinManager not yet loaded!");
        }
        return this.controller;
    }

    @Override
    public void reload(@NotNull Plugin plugin, Settings settings) {
        this.controller.reload();
    }
}
