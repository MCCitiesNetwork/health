package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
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
import com.minecraftcitiesnetwork.health.disease.NexoItemLookup;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.DurationFormatter;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class InteractListener implements Listener {
    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;
    private final DiseaseManager diseaseManager;
    private final MessageContainer messageContainer;

    public InteractListener(
            @NotNull PlayerManager playerManager,
            @NotNull GameModelRegistry<Treatment> treatmentRegistry,
            @NotNull GameModelRegistry<Vaccine> vaccineRegistry,
            @NotNull DiseaseManager diseaseManager,
            @NotNull MessageContainer messageContainer
    ) {
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
        this.vaccineRegistry = vaccineRegistry;
        this.diseaseManager = diseaseManager;
        this.messageContainer = messageContainer;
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
        Optional<ItemTreatment> optionalTreatment = NexoItemLookup.treatmentFor(this.treatmentRegistry, id);
        if (optionalTreatment.isPresent()) {
            ItemTreatment treatment = optionalTreatment.get();
            if (!treatment.data().selfAdministerable()) {
                player.sendMessage(this.messageContainer.prefixedTemplate("treatment.self-admin-disabled",
                        Placeholder.component("treatment", treatment.displayName())));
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
        Optional<Vaccine> optionalVaccine = NexoItemLookup.vaccineFor(this.vaccineRegistry, id);
        if (optionalVaccine.isEmpty()) {
            return;
        }
        Vaccine vaccine = optionalVaccine.get();
        if (!vaccine.data().selfAdministerable()) {
            player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.self-admin-disabled",
                    Placeholder.component("vaccine", vaccine.name())));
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
        player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.administered-self",
                Placeholder.component("vaccine", vaccine.name()),
                Placeholder.unparsed("duration", protectionLength(vaccine))));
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
        Optional<ItemTreatment> optionalTreatment = NexoItemLookup.treatmentFor(this.treatmentRegistry, id);
        if (optionalTreatment.isPresent()) {
            OnlinePlayer applicator = this.playerManager.getOnlinePlayer(player);
            OnlinePlayer targetPlayer = this.playerManager.getOnlinePlayer(target);
            if (applicator == null || targetPlayer == null) {
                CommandUtil.sendSessionNotReady(this.messageContainer, player);
                event.setCancelled(true);
                return;
            }
            ItemTreatment treatment = optionalTreatment.get();
            if (!player.hasPermission(Permissions.BYPASS_TREATMENT_REGION_PERMISSION)
                    && this.diseaseManager.isTreatmentDisabledForOthers(treatment, target.getLocation())) {
                player.sendMessage(this.messageContainer.prefixedMessageFor("treatment.region-disabled"));
                event.setCancelled(true);
                return;
            }
            if (!treatment.data().administerableToOthers()) {
                player.sendMessage(this.messageContainer.prefixedTemplate("treatment.other-admin-disabled",
                        Placeholder.component("treatment", treatment.displayName())));
                event.setCancelled(true);
                return;
            }
            targetPlayer.applyTreatment(treatment, applicator);
            consume(itemStack, player);
            event.setCancelled(true);
            return;
        }
        Optional<Vaccine> optionalVaccine = NexoItemLookup.vaccineFor(this.vaccineRegistry, id);
        if (optionalVaccine.isEmpty()) {
            return;
        }
        Vaccine vaccine = optionalVaccine.get();
        if (!vaccine.data().administerableToOthers()) {
            player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.other-admin-disabled",
                    Placeholder.component("vaccine", vaccine.name())));
            event.setCancelled(true);
            return;
        }
        OnlinePlayer targetPlayer = this.playerManager.getOnlinePlayer(target);
        if (targetPlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, player);
            event.setCancelled(true);
            return;
        }
        targetPlayer.addVaccine(vaccine);
        String duration = protectionLength(vaccine);
        player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.administered-other",
                Placeholder.component("vaccine", vaccine.name()),
                Placeholder.component("target", target.name()),
                Placeholder.unparsed("duration", duration)));
        target.sendMessage(this.messageContainer.prefixedTemplate("vaccine.received-other",
                Placeholder.component("vaccine", vaccine.name()),
                Placeholder.component("actor", player.name()),
                Placeholder.unparsed("duration", duration)));
        consume(itemStack, player);
        event.setCancelled(true);
    }

    @NotNull
    private String protectionLength(@NotNull Vaccine vaccine) {
        return DurationFormatter.format(this.messageContainer, vaccine.data().protectionLength());
    }

    private static void consume(@NotNull ItemStack itemStack, @NotNull Player player) {
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.updateInventory();
    }


}

