package tr.zeltuv.democracy.manager;

import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.Settings;

import javax.annotation.Nonnull;

public interface IManager {

    void load(Plugin plugin, Settings settings);

    void unload();

    default void reload(@Nonnull Plugin plugin, Settings settings) {
    }
}

