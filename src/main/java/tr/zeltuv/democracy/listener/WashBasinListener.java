package tr.zeltuv.democracy.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import tr.zeltuv.democracy.basin.WashBasinController;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

import javax.annotation.Nonnull;
import java.time.Instant;

public class WashBasinListener implements Listener {

    private final WashBasinController controller;
    private final UserManager userManager;

    public WashBasinListener(@Nonnull WashBasinController controller, @Nonnull UserManager userManager) {
        this.controller = controller;
        this.userManager = userManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(@Nonnull BlockBreakEvent event) {
        this.controller.removePositionAsync(event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(@Nonnull PlayerInteractEvent event) {
        if (event.getInteractionPoint() == null || !this.controller.isWashBasin(event.getInteractionPoint())) {
            return;
        }
        OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(event.getPlayer());
        KeyValueStore valueStore = onlinePlayer.keyValueStore();
        valueStore.value(WashBasinController.WASH_BASIN_LAST_INTERACTION, Instant.now());
    }

}
