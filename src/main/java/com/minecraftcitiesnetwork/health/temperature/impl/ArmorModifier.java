package com.minecraftcitiesnetwork.health.temperature.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;

import java.util.HashMap;
import java.util.Map;

public class ArmorModifier extends TempModifier {
    private final Map<EquipmentSlot, Double> temperaturePerArmor = new HashMap<>();

    public ArmorModifier(PluginConfiguration configuration) {
        super("armor");
        for (Map.Entry<String, Double> entry : configuration.root().temperature().armor().entrySet()) {
            this.temperaturePerArmor.put(EquipmentSlot.valueOf(entry.getKey()), entry.getValue());
        }
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        double total = 0.0;
        for (Map.Entry<EquipmentSlot, Double> equipmentSlotDoubleEntry : this.temperaturePerArmor.entrySet()) {
            EquipmentSlot slot = equipmentSlotDoubleEntry.getKey();
            double amount = equipmentSlotDoubleEntry.getValue();
            if (player.getInventory().getItem(slot).isEmpty()) {
                continue;
            }
            total += amount;
        }
        return total;
    }
}
