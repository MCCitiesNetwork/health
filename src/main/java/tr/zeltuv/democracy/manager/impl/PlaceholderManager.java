/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.Settings;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.papi.DiseasePlaceholder;

import javax.annotation.Nonnull;

public class PlaceholderManager implements IManager {

    private final PlayerManager playerManager;

    public PlaceholderManager(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public void load(Plugin plugin, Settings settings) {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DiseasePlaceholder(this.playerManager).register();
        }
    }

    @Override
    public void unload() {
    }
}

