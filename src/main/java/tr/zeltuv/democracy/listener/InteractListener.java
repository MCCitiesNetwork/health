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

import de.tr7zw.changeme.nbtapi.NBT;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.PillTreatment;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

import javax.annotation.Nonnull;
import java.util.ArrayList;

public class InteractListener implements Listener {
    private final UserManager userManager;
    private final DiseaseManager diseaseManager;

    public InteractListener(@Nonnull UserManager userManager, @Nonnull DiseaseManager diseaseManager) {
        this.userManager = userManager;
        this.diseaseManager = diseaseManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType() == Material.AIR) {
            return;
        }
        if (!((Boolean) NBT.get(itemStack, readableNBT -> {return readableNBT.hasTag("cureId");}))) {
            return;
        }
        PillTreatment treatment = this.diseaseManager.getTreatments().get(NBT.get(itemStack, readableNBT -> {return readableNBT.getString("cureId");}));
        if (treatment == null) {
            return;
        }
        event.setCancelled(true);
        player.updateInventory();
        OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(player);
        ArrayList<Disease> diseasesToCure = new ArrayList<>();
        for (String curedDisease : treatment.data().curedDiseases()) {
            if (!onlinePlayer.getDiseases().containsKey(curedDisease)) continue;
            diseasesToCure.add(onlinePlayer.getDiseases().get(curedDisease));
        }
        if (diseasesToCure.isEmpty()) {
            return;
        }
        for (Disease disease : diseasesToCure) {
            disease.cure(onlinePlayer);
        }
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType() == Material.AIR) {
            return;
        }
        if (!NBT.get(itemStack, readableNBT -> {return readableNBT.hasTag("cureId");})) {
            return;
        }
        PillTreatment treatment = this.diseaseManager.getTreatments().get(NBT.get(itemStack, readableNBT -> {return readableNBT.getString("cureId");}));
        if (treatment == null) {
            return;
        }
        event.setCancelled(true);
        player.updateInventory();
        OnlinePlayer targetPlayer = this.userManager.getOnlinePlayer(player);
        ArrayList<Disease> diseasesToCure = new ArrayList<>();
        for (String curedDisease : treatment.data().curedDiseases()) {
            if (!targetPlayer.getDiseases().containsKey(curedDisease)) continue;
            diseasesToCure.add(targetPlayer.getDiseases().get(curedDisease));
        }
        if (diseasesToCure.isEmpty()) {
            return;
        }
        for (Disease disease : diseasesToCure) {
            disease.cure(targetPlayer);
        }
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
    }
}

