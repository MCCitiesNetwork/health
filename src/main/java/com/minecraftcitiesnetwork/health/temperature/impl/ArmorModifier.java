package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class ArmorModifier implements TempModifier {

    private final Map<EquipmentSlot, Double> temperaturePerArmor = new EnumMap<>(EquipmentSlot.class);

    public ArmorModifier(@NotNull Map<String, Double> settings) {
        settings.forEach((slot, temperature) ->
                this.temperaturePerArmor.put(EquipmentSlot.valueOf(slot), temperature));
    }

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
