package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record ArmorModifier(@NotNull Map<EquipmentSlot, Double> temperaturePerArmor) implements TempModifier {

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        PlayerInventory inventory = onlinePlayer.getPlayer().getInventory();
        double total = 0.0;
        for (Map.Entry<EquipmentSlot, Double> entry : this.temperaturePerArmor.entrySet()) {
            if (!inventory.getItem(entry.getKey()).isEmpty()) {
                total += entry.getValue();
            }
        }
        return total;
    }
}
