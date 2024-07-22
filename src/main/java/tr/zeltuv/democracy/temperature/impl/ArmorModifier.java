/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.EquipmentSlot
 */
package tr.zeltuv.democracy.temperature.impl;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

public class ArmorModifier extends TempModifier {
    private Map<EquipmentSlot, Double> temperaturePerArmor = new HashMap<>();

    public ArmorModifier() {
        super("armor");
        for (String key : Configuration.CONFIGURATION.getFileConfiguration().getConfigurationSection("temperature-per-armor").getKeys(false)) {
            this.temperaturePerArmor.put(EquipmentSlot.valueOf(key), Configuration.CONFIGURATION.getDouble("temperature-per-armor." + key));
        }
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        double total = 0.0;
        for (Map.Entry<EquipmentSlot, Double> equipmentSlotDoubleEntry : this.temperaturePerArmor.entrySet()) {
            EquipmentSlot slot = equipmentSlotDoubleEntry.getKey();
            double amount = equipmentSlotDoubleEntry.getValue();
            if (player.getInventory().getItem(slot).isEmpty()) continue;
            total += amount;
        }
        return total;
    }
}

