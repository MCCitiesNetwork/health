/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package tr.zeltuv.democracy.utils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.utils.ItemBuilder;

public class Utils {
    private static DecimalFormat decimalFormat = new DecimalFormat("#.##");

    public static String diseasesToString(List<String> diseaseSet) {
        StringJoiner stringJoiner = new StringJoiner(",");
        diseaseSet.forEach(stringJoiner::add);
        return stringJoiner.toString();
    }

    public static List<String> fromStringToDisease(String str) {
        if (str.isBlank() || str.isEmpty()) {
            return new ArrayList<String>();
        }
        return Arrays.stream(str.split(",")).collect(Collectors.toList());
    }

    public static void fillInv(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); ++i) {
            if (inventory.getItem(i) != null) continue;
            inventory.setItem(i, (ItemStack)new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name("§c"));
        }
    }

    public static double getRandomDouble(int min, int max, String pattern) {
        double full = (int)Math.floor(Math.random() * (double)(max - min + 1) + (double)min);
        double decimal = Math.random();
        DecimalFormat decimalFormat = new DecimalFormat(pattern);
        return Double.parseDouble(decimalFormat.format(full + decimal).replace(",", "."));
    }

    public static String format(double d) {
        return decimalFormat.format(d).replace(",", ".");
    }

    public static Iterator<Block> getNearbyBlocks(Location location, int radius) {
        ArrayList<Block> blocks = new ArrayList<Block>();
        for (int x = location.getBlockX() - radius; x <= location.getBlockX() + radius; ++x) {
            for (int y = location.getBlockY() - radius; y <= location.getBlockY() + radius; ++y) {
                for (int z = location.getBlockZ() - radius; z <= location.getBlockZ() + radius; ++z) {
                    blocks.add(location.getWorld().getBlockAt(x, y, z));
                }
            }
        }
        return blocks.iterator();
    }
}

