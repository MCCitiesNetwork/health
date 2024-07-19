
package tr.zeltuv.democracy.listener;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.impl.TreatmentRegistry;

import javax.annotation.Nonnull;

public class HoldListener implements Listener {

    private final TreatmentRegistry treatmentRegistry;

    public HoldListener(@Nonnull TreatmentRegistry treatmentRegistry) {
        this.treatmentRegistry = treatmentRegistry;
    }


    @EventHandler
    public void onItemHold(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getItem(event.getNewSlot());
        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }
        CustomStack customStack = CustomStack.byItemStack(itemStack);
        if (customStack == null || !this.treatmentRegistry.isTreatment(customStack.getNamespacedID())) {
            return;
        }
        Component message = Configuration.message("cure-held-message", true);
        player.sendActionBar(message);
    }
}

