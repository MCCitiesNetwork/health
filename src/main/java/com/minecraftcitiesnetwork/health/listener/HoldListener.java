package com.minecraftcitiesnetwork.health.listener;

import com.minecraftcitiesnetwork.health.disease.Administerable;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import org.jetbrains.annotations.NotNull;


public class HoldListener implements Listener {

    private final MessageContainer messageContainer;
    private final DiseaseManager diseaseManager;

    public HoldListener(@NotNull DiseaseManager diseaseManager, @NotNull MessageContainer messageContainer) {
        this.diseaseManager = diseaseManager;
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
        this.diseaseManager.administerableFor(id).ifPresent(item -> {
            switch (item) {
                case Treatment treatment -> sendHint(player, treatment,
                        "hold.cure", "hold.cure-self-only", "hold.cure-others-only");
                case Vaccine vaccine -> sendHint(player, vaccine,
                        "hold.vaccine", "hold.vaccine-self-only", "hold.vaccine-others-only");
            }
        });
    }

    /** Shows the hint matching the item's administration modes, or nothing if it can be used on nobody. */
    private void sendHint(
            @NotNull Player player,
            @NotNull Administerable item,
            @NotNull String bothKey,
            @NotNull String selfOnlyKey,
            @NotNull String othersOnlyKey
    ) {
        if (!item.selfAdministerable() && !item.administerableToOthers()) {
            return;
        }
        String key = !item.selfAdministerable() ? othersOnlyKey
                : item.administerableToOthers() ? bothKey : selfOnlyKey;
        player.sendActionBar(this.messageContainer.template(key,
                Placeholder.component("name", item.name())));
    }
}
