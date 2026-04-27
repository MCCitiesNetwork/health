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
import com.minecraftcitiesnetwork.health.disease.SurgeryTreatment;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryStep;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.surgery.SurgeryService;
import com.minecraftcitiesnetwork.health.surgery.SurgerySession;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class HoldListener implements Listener {

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;
    private final SurgeryService surgeryService;

    public HoldListener(
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull GameModelRegistry<Vaccine> vaccineRegistry,
            @Nonnull MessageContainer messageContainer,
            @Nonnull SurgeryService surgeryService) {
        this.treatmentRegistry = treatmentRegistry;
        this.vaccineRegistry = vaccineRegistry;
        this.messageContainer = messageContainer;
        this.surgeryService = surgeryService;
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
        SurgerySession session = this.surgeryService.sessionManager().bySurgeon(player.getUniqueId());
        if (session != null) {
            SurgeryTreatment surgery = this.surgeryService.surgeryById(session.procedureId());
            if (surgery != null && session.currentStepIndex() < surgery.procedure().steps().size()) {
                SurgeryStep step = surgery.procedure().steps().get(session.currentStepIndex());
                player.sendActionBar(step.instruction());
                return;
            }
        }
        boolean isSurgeryStart = this.treatmentRegistry.values().stream()
                .filter(SurgeryTreatment.class::isInstance)
                .map(SurgeryTreatment.class::cast)
                .anyMatch(surgery -> {
                    var steps = surgery.procedure().steps();
                    return !steps.isEmpty() && steps.getFirst().nexoId().equals(id);
                });
        if (isSurgeryStart) {
            player.sendActionBar(this.messageContainer.prefixedMessageFor("hold.surgery"));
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

