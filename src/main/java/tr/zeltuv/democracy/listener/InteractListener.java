/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 *  tr.zeltuv.democracy.loader.nbtapi.changeme.nbtapi.NBT
 */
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
    private final TreatmentUtil treatmentUtil;

    public InteractListener(
            @Nonnull PlayerManager playerManager,
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull TreatmentUtil treatmentUtil
    ) {
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
        this.treatmentUtil = treatmentUtil;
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
        // FIXME self treatment?
        this.treatmentUtil.applyTreatment(onlinePlayer, onlinePlayer, treatment);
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
        this.treatmentUtil.applyTreatment(applicator, targetPlayer, treatment);

        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
        event.setCancelled(true);
    }
}

