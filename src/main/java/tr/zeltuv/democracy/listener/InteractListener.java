package tr.zeltuv.democracy.listener;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.TreatmentUtil;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Optional;

public class InteractListener implements Listener {
    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;

    public InteractListener(
            @Nonnull PlayerManager playerManager,
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry
    ) {
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !event.getAction().isLeftClick()) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            return;
        }
        CustomStack customStack = CustomStack.byItemStack(itemStack);
        if (customStack == null) {
            return;
        }
        Optional<Treatment> optionalTreatment = this.treatmentRegistry.getFor(customStack.getNamespacedID());
        if (optionalTreatment.isEmpty()) {
            return;
        }
        Treatment treatment = optionalTreatment.get();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        onlinePlayer.applyTreatment(treatment, onlinePlayer);
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
        event.setCancelled(true);
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof Player target)) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            return;
        }
        CustomStack customStack = CustomStack.byItemStack(itemStack);
        if (customStack == null) {
            return;
        }
        Optional<Treatment> optionalTreatment = this.treatmentRegistry.getFor(customStack.getNamespacedID());
        if (optionalTreatment.isEmpty()) {
            return;
        }
        OnlinePlayer applicator = this.playerManager.getOnlinePlayer(player);
        OnlinePlayer targetPlayer = this.playerManager.getOnlinePlayer(target);
        Treatment treatment = optionalTreatment.get();
        targetPlayer.applyTreatment(treatment, applicator);
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
        event.setCancelled(true);
    }
}

