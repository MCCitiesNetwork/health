package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

import java.util.HashMap;
import java.util.Map;

public class ArmorModifier extends TempModifier {
    private final Map<EquipmentSlot, Double> temperaturePerArmor = new HashMap<>();

    public ArmorModifier(PluginConfiguration configuration) {
        super("armor");
        for (String key : configuration.getFileConfiguration().getConfigurationSection("temperature.armor").getKeys(false)) {
            this.temperaturePerArmor.put(EquipmentSlot.valueOf(key),
                    configuration.getDouble("temperature.armor." + key));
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
