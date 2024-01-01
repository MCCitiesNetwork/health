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

import java.util.ArrayList;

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
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.craft.Cure;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

public class InteractListener
implements Listener {
    private DiseasePlugin plugin;
    private DiseaseManager diseaseManager;

    public InteractListener(DiseasePlugin diseasePlugin, DiseaseManager diseaseManager) {
        this.plugin = diseasePlugin;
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
        if (!((Boolean) NBT.get((ItemStack)itemStack, readableNBT -> {return readableNBT.hasTag("cureId");}))) {
            return;
        }
        Cure cure = this.diseaseManager.getCures().get(NBT.get((ItemStack)itemStack, readableNBT -> {return readableNBT.getString("cureId");}));
        if (cure == null) {
            return;
        }
        event.setCancelled(true);
        player.updateInventory();
        OnlinePlayer onlinePlayer = this.plugin.userManager.getUsers().get(player);
        ArrayList<Disease> diseasesToCure = new ArrayList<Disease>();
        for (String curedDisease : cure.getCuredDiseases()) {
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
        if (!(event.getRightClicked() instanceof Player)) {
            return;
        }
        Player target = (Player)event.getRightClicked();
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType() == Material.AIR) {
            return;
        }
        if (!NBT.get(itemStack, readableNBT -> {return readableNBT.hasTag("cureId");})) {
            return;
        }
        Cure cure = this.diseaseManager.getCures().get(NBT.get(itemStack, readableNBT -> {return readableNBT.getString("cureId");}));
        if (cure == null) {
            return;
        }
        event.setCancelled(true);
        player.updateInventory();
        OnlinePlayer targetPlayer = this.plugin.userManager.getUsers().get(target);
        ArrayList<Disease> diseasesToCure = new ArrayList<Disease>();
        for (String curedDisease : cure.getCuredDiseases()) {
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

