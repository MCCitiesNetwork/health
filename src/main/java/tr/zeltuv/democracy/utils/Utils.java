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

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class Utils {

    private Utils() {
        throw new IllegalStateException("Static Utils class cannot be instantiated");
    }
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    public static String diseasesToString(List<String> diseaseSet) {
        StringJoiner stringJoiner = new StringJoiner(",");
        diseaseSet.forEach(stringJoiner::add);
        return stringJoiner.toString();
    }

    public static List<String> fromStringToDisease(String str) {
        if (str.isBlank() || str.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(str.split(",")).collect(Collectors.toList());
    }

    @Deprecated
    public static double getRandomDouble(int min, int max, String pattern) {
        double full = (int)Math.floor(Math.random() * (double)(max - min + 1) + (double)min);
        double decimal = Math.random();
        DecimalFormat decimalFormat = new DecimalFormat(pattern);
        return Double.parseDouble(decimalFormat.format(full + decimal).replace(",", "."));
    }

    public static boolean shouldRollPercent(double chance) {
        if (chance < 0 || chance > 100) {
            throw new IllegalArgumentException("Invalid percentage: " + chance);
        }
        if (chance == 0) {
            return false;
        }
        double value = ThreadLocalRandom.current().nextDouble(0, 100);
        return chance < value;
    }

    public static String format(double d) {
        return DECIMAL_FORMAT.format(d).replace(",", ".");
    }

    public static Iterator<Block> getNearbyBlocks(@Nonnull Location location, int radius) {
        List<Block> blocks = new ArrayList<>(radius * radius * radius);
        World world = location.getWorld();
        int blockX = location.getBlockX();
        int blockY = location.getBlockY();
        int blockZ = location.getBlockZ();
        for (int x = blockX - radius; x <= blockX + radius; ++x) {
            for (int y = blockY - radius; y <= blockY + radius; ++y) {
                for (int z = blockZ - radius; z <= blockZ + radius; ++z) {
                    blocks.add(world.getBlockAt(x, y, z));
                }
            }
        }
        return blocks.iterator();
    }
}

