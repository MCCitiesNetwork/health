package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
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
        if (event.getHand() == EquipmentSlot.HAND && event.getAction().isLeftClick()) {
            administer(event, event.getPlayer(), event.getPlayer());
        }
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() == EquipmentSlot.HAND && event.getRightClicked() instanceof Player target) {
            administer(event, event.getPlayer(), target);
        }
    }

    /** Uses the treatment or vaccine {@code player} is holding on {@code target}, who may be themselves. */
    private void administer(@NotNull Cancellable event, @NotNull Player player, @NotNull Player target) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        String id = itemStack.getType().isAir() ? null : NexoItems.idFromItem(itemStack);
        if (id == null) {
            return;
        }
        Optional<ItemTreatment> treatment = NexoItemLookup.treatmentFor(this.treatmentRegistry, id);
        Optional<Vaccine> vaccine = NexoItemLookup.vaccineFor(this.vaccineRegistry, id);
        if (treatment.isEmpty() && vaccine.isEmpty()) {
            return;
        }
        boolean used = treatment.isPresent()
                ? treat(treatment.get(), player, target)
                : vaccinate(vaccine.get(), player, target);
        if (used) {
            itemStack.setAmount(itemStack.getAmount() - 1);
            player.updateInventory();
        }
        event.setCancelled(true);
    }

    private boolean treat(@NotNull ItemTreatment treatment, @NotNull Player player, @NotNull Player target) {
        boolean self = player.equals(target);
        if (!self && !player.hasPermission(Permissions.BYPASS_TREATMENT_REGION_PERMISSION)
                && this.diseaseManager.isTreatmentDisabledForOthers(treatment, target.getLocation())) {
            player.sendMessage(this.messageContainer.prefixedMessageFor("treatment.region-disabled"));
            return false;
        }
        if (!(self ? treatment.data().selfAdministerable() : treatment.data().administerableToOthers())) {
            player.sendMessage(this.messageContainer.prefixedTemplate(
                    self ? "treatment.self-admin-disabled" : "treatment.other-admin-disabled",
                    Placeholder.component("treatment", treatment.displayName())));
            return false;
        }
        OnlinePlayer applicator = this.playerManager.getOnlinePlayer(player);
        OnlinePlayer patient = this.playerManager.getOnlinePlayer(target);
        if (applicator == null || patient == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, player);
            return false;
        }
        patient.applyTreatment(treatment, applicator);
        return true;
    }

    private boolean vaccinate(@NotNull Vaccine vaccine, @NotNull Player player, @NotNull Player target) {
        boolean self = player.equals(target);
        TagResolver name = Placeholder.component("vaccine", vaccine.name());
        if (!(self ? vaccine.data().selfAdministerable() : vaccine.data().administerableToOthers())) {
            player.sendMessage(this.messageContainer.prefixedTemplate(
                    self ? "vaccine.self-admin-disabled" : "vaccine.other-admin-disabled", name));
            return false;
        }
        OnlinePlayer patient = this.playerManager.getOnlinePlayer(target);
        if (patient == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, player);
            return false;
        }
        patient.addVaccine(vaccine);
        TagResolver duration = Placeholder.unparsed("duration",
                DurationFormatter.format(this.messageContainer, vaccine.data().protectionLength()));
        if (self) {
            player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.administered-self", name, duration));
            return true;
        }
        player.sendMessage(this.messageContainer.prefixedTemplate("vaccine.administered-other", name, duration,
                Placeholder.component("target", target.name())));
        target.sendMessage(this.messageContainer.prefixedTemplate("vaccine.received-other", name, duration,
                Placeholder.component("actor", player.name())));
        return true;
    }
}
