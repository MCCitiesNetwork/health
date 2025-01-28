package tr.zeltuv.democracy.listener;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class HoldListener implements Listener {

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Treatment> treatmentRegistry;

    public HoldListener(
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull MessageContainer messageContainer) {
        this.treatmentRegistry = treatmentRegistry;
        this.messageContainer = messageContainer;
    }


    @EventHandler
    public void onItemHold(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getItem(event.getNewSlot());
        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }
        String id = NexoItems.idFromItem(itemStack);
        if (id == null || !this.treatmentRegistry.isRegistered(id)) {
            return;
        }
        Component message = this.messageContainer.prefixedMessageFor("cure-held-message");
        player.sendActionBar(message);
    }
}

