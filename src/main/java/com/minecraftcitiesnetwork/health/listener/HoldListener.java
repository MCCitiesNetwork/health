package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class HoldListener implements Listener {

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;

    public HoldListener(
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull GameModelRegistry<Vaccine> vaccineRegistry,
            @Nonnull MessageContainer messageContainer) {
        this.treatmentRegistry = treatmentRegistry;
        this.vaccineRegistry = vaccineRegistry;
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
        if (id == null) {
            return;
        }
        boolean isTreatment = this.treatmentRegistry.values().stream()
                .filter(ItemTreatment.class::isInstance)
                .map(ItemTreatment.class::cast)
                .anyMatch(treatment -> treatment.data().nexoId().equals(id));
        if (isTreatment) {
            Component message = this.messageContainer.prefixedMessageFor("hold.cure");
            player.sendActionBar(message);
            return;
        }
        boolean isVaccine = this.vaccineRegistry.values().stream()
                .anyMatch(vaccine -> vaccine.data().nexoId().equals(id));
        if (isVaccine) {
            Component message = this.messageContainer.prefixedMessageFor("hold.vaccine");
            player.sendActionBar(message);
        }
    }
}

