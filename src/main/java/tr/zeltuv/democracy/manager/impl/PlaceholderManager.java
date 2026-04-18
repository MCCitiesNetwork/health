package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.papi.DiseasePlaceholder;

import javax.annotation.Nonnull;

public class PlaceholderManager implements IManager {

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;
    private DiseasePlaceholder diseasePlaceholder;

    public PlaceholderManager(@Nonnull PlayerManager playerManager,
                              @Nonnull MessageContainer messageContainer,
                              @Nonnull PluginConfiguration pluginConfiguration) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.pluginConfiguration = pluginConfiguration;
    }

    private boolean papiEnabled(Plugin plugin) {
        Plugin papi = plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI");
        return papi != null && papi.isEnabled();
    }

    @Override
    public void load(Plugin plugin) {
        if (papiEnabled(plugin)) {
            this.diseasePlaceholder = new DiseasePlaceholder(this.playerManager, this.messageContainer, this.pluginConfiguration);
            this.diseasePlaceholder.register();
        }
    }

    @Override
    public void unload() {
        if (this.diseasePlaceholder != null) {
            this.diseasePlaceholder.unregister();
        }
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        unload();
        load(plugin);
    }
}

