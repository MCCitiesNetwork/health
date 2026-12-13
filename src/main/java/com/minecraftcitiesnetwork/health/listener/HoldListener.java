package com.minecraftcitiesnetwork.health.listener;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import com.minecraftcitiesnetwork.health.disease.NexoItemLookup;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;


public class HoldListener implements Listener {

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;

    public HoldListener(
            @NotNull GameModelRegistry<Treatment> treatmentRegistry,
            @NotNull GameModelRegistry<Vaccine> vaccineRegistry,
            @NotNull MessageContainer messageContainer) {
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
        NexoItemLookup.treatmentFor(this.treatmentRegistry, id).ifPresentOrElse(
                treatment -> sendHint(player, treatment.displayName(),
                        treatment.data().selfAdministerable(), treatment.data().administerableToOthers(),
                        "hold.cure", "hold.cure-self-only", "hold.cure-others-only"),
                () -> NexoItemLookup.vaccineFor(this.vaccineRegistry, id).ifPresent(
                        vaccine -> sendHint(player, vaccine.name(),
                                vaccine.data().selfAdministerable(), vaccine.data().administerableToOthers(),
                                "hold.vaccine", "hold.vaccine-self-only", "hold.vaccine-others-only")));
    }

    /** Shows the hint matching the item's administration modes, or nothing if it can be used on nobody. */
    private void sendHint(
            @NotNull Player player,
            @NotNull Component itemName,
            boolean selfAdministerable,
            boolean toOthers,
            @NotNull String bothKey,
            @NotNull String selfOnlyKey,
            @NotNull String othersOnlyKey
    ) {
        if (!selfAdministerable && !toOthers) {
            return;
        }
        String key = selfAdministerable
                ? (toOthers ? bothKey : selfOnlyKey)
                : othersOnlyKey;
        player.sendActionBar(this.messageContainer.template(key,
                Placeholder.component("name", itemName)));
    }
}
