package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public class PlayerUpdateTask implements Runnable {

    private final PlayerManager playerManager;

    public PlayerUpdateTask(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public BukkitTask scheduleTask(@Nonnull Plugin plugin) {
        return plugin.getServer().getScheduler().runTaskTimer(plugin, this, 0, 20L);
    }

    @Override
    public void run() {
        for (OnlinePlayer onlinePlayer : this.playerManager.onlinePlayers()) {
            onlinePlayer.tick();
        }
    }
}
