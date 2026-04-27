package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.SurgeryTreatment;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.surgery.SurgeryService;
import com.minecraftcitiesnetwork.health.surgery.SurgerySession;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Optional;

public class InteractListener implements Listener {
    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;
    private final DiseaseManager diseaseManager;
    private final MessageContainer messageContainer;
    private final SurgeryService surgeryService;

    public InteractListener(
            @Nonnull PlayerManager playerManager,
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull GameModelRegistry<Vaccine> vaccineRegistry,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull MessageContainer messageContainer,
            @Nonnull SurgeryService surgeryService
    ) {
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
        this.vaccineRegistry = vaccineRegistry;
        this.diseaseManager = diseaseManager;
        this.messageContainer = messageContainer;
        this.surgeryService = surgeryService;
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
        String id = NexoItems.idFromItem(itemStack);
        if (id == null) {
            return;
        }
        Optional<Treatment> optionalTreatment = findTreatmentByNexoId(id);
        if (optionalTreatment.isPresent()) {
            ItemTreatment treatment = (ItemTreatment) optionalTreatment.get();
            if (!treatment.data().selfAdministerable()) {
                Component message = this.messageContainer.prefixedMessageFor("treatment.self-admin-disabled");
                player.sendMessage(message);
                event.setCancelled(true);
                return;
            }
            OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
            if (onlinePlayer == null) {
                CommandUtil.sendSessionNotReady(this.messageContainer, player);
                event.setCancelled(true);
                return;
            }
            onlinePlayer.applyTreatment(treatment, onlinePlayer);
            consume(itemStack, player);
            event.setCancelled(true);
            return;
        }
        Optional<Vaccine> optionalVaccine = findVaccineByNexoId(id);
        if (optionalVaccine.isEmpty()) {
            return;
        }
        Vaccine vaccine = optionalVaccine.get();
        if (!vaccine.data().selfAdministerable()) {
            Component message = this.messageContainer.prefixedMessageFor("vaccine.self-admin-disabled");
            player.sendMessage(message);
            event.setCancelled(true);
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, player);
            event.setCancelled(true);
            return;
        }
        onlinePlayer.addVaccine(vaccine);
        Component message = this.messageContainer.prefixedMessageFor("vaccine.administered-self");
        player.sendMessage(message);
        consume(itemStack, player);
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
        String id = NexoItems.idFromItem(itemStack);
        if (id == null) {
            return;
        }
        OnlinePlayer applicator = this.playerManager.getOnlinePlayer(player);
        OnlinePlayer targetPlayer = this.playerManager.getOnlinePlayer(target);
        if (applicator != null && targetPlayer != null) {
            SurgerySession activeSession = this.surgeryService.sessionManager().bySurgeon(player.getUniqueId());
            if (activeSession != null) {
                if (this.surgeryService.handleStep(applicator, targetPlayer, activeSession, id)) {
                    consume(itemStack, player);
                    event.setCancelled(true);
                }
                return;
            }
            Optional<SurgeryTreatment> surgeryStart = this.surgeryService.findSurgeryStartingWith(id);
            if (surgeryStart.isPresent()) {
                if (this.surgeryService.tryStart(applicator, targetPlayer, surgeryStart.get())) {
                    consume(itemStack, player);
                }
                event.setCancelled(true);
                return;
            }
        }
        Optional<Treatment> optionalTreatment = findTreatmentByNexoId(id);
        if (optionalTreatment.isPresent()) {
            if (applicator == null || targetPlayer == null) {
                CommandUtil.sendSessionNotReady(this.messageContainer, player);
                event.setCancelled(true);
                return;
            }
            ItemTreatment treatment = (ItemTreatment) optionalTreatment.get();
            if (!player.hasPermission(Permissions.BYPASS_TREATMENT_REGION_PERMISSION)
                    && this.diseaseManager.isTreatmentDisabledForOthers(treatment, target.getLocation())) {
                event.setCancelled(true);
                return;
            }
            if (!treatment.data().administerableToOthers()) {
                Component message = this.messageContainer.prefixedMessageFor("treatment.other-admin-disabled");
                player.sendMessage(message);
                event.setCancelled(true);
                return;
            }
            targetPlayer.applyTreatment(treatment, applicator);
            consume(itemStack, player);
            event.setCancelled(true);
            return;
        }
        Optional<Vaccine> optionalVaccine = findVaccineByNexoId(id);
        if (optionalVaccine.isEmpty()) {
            return;
        }
        Vaccine vaccine = optionalVaccine.get();
        if (!vaccine.data().administerableToOthers()) {
            Component message = this.messageContainer.prefixedMessageFor("vaccine.other-admin-disabled");
            player.sendMessage(message);
            event.setCancelled(true);
            return;
        }
        if (targetPlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, player);
            event.setCancelled(true);
            return;
        }
        targetPlayer.addVaccine(vaccine);
        Component message = this.messageContainer.prefixedTemplate("vaccine.administered-other",
                Placeholder.unparsed("target", target.getName()));
        player.sendMessage(message);
        Component targetMessage = this.messageContainer.prefixedTemplate("vaccine.received-other",
                Placeholder.unparsed("player", player.getName()));
        target.sendMessage(targetMessage);
        consume(itemStack, player);
        event.setCancelled(true);
    }

    private static void consume(@Nonnull ItemStack itemStack, @Nonnull Player player) {
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
    }

    @Nonnull
    private Optional<Treatment> findTreatmentByNexoId(@Nonnull String nexoId) {
        return this.treatmentRegistry.values().stream()
                .filter(ItemTreatment.class::isInstance)
                .map(ItemTreatment.class::cast)
                .filter(treatment -> treatment.data().nexoId().equals(nexoId))
                .map(Treatment.class::cast)
                .findFirst();
    }

    @Nonnull
    private Optional<Vaccine> findVaccineByNexoId(@Nonnull String nexoId) {
        return this.vaccineRegistry.values().stream()
                .filter(vaccine -> vaccine.data().nexoId().equals(nexoId))
                .findFirst();
    }
}

