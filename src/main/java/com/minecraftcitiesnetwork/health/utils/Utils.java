package com.minecraftcitiesnetwork.health.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class Utils {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    private Utils() {
        throw new IllegalStateException("Static Utils class cannot be instantiated");
    }

    public static String formatDuration(@Nonnull Duration duration) {
        return new TemporalDuration(duration).toString();
    }

    public static boolean shouldRollPercent(double chance) {
        if (chance < 0 || chance > 100) {
            throw new IllegalArgumentException("Invalid percentage: " + chance);
        }
        if (chance == 100) {
            return true;
        }
        if (chance == 0) {
            return false;
        }
        double value = ThreadLocalRandom.current().nextDouble(0, 100);
        return value < chance;
    }

    public static String toTitleCase(@Nonnull String text) {
        String[] split = text.split(" ");
        for (int i = 0; i < split.length; i++) {
            String raw = split[i];
            if (raw.length() > 1) {
                String formatted = Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
                split[i] = formatted;
            }
        }
        StringJoiner joiner = new StringJoiner(" ");
        for (String s : split) {
            joiner.add(s);
        }
        return joiner.toString();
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

    public static boolean findBlockNearby(@Nonnull BiPredicate<Block, Material> processor,
                                          @Nonnull Location source,
                                          int radius) {
        World world = Objects.requireNonNull(source.getWorld(), "Source world cannot be null!");
        int blockX = source.getBlockX();
        int blockY = source.getBlockY();
        int blockZ = source.getBlockZ();
        for (int x = blockX - radius; x <= blockX + radius; ++x) {
            for (int y = blockY - radius; y <= blockY + radius; ++y) {
                for (int z = blockZ - radius; z <= blockZ + radius; ++z) {
                    Block block = world.getBlockAt(x, y, z);
                    if (processor.test(block, block.getType())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean findBlockNearby(@Nonnull Predicate<Block> processor,
                                          @Nonnull Location source,
                                          int radius) {
        World world = Objects.requireNonNull(source.getWorld(), "Source world cannot be null!");
        int blockX = source.getBlockX();
        int blockY = source.getBlockY();
        int blockZ = source.getBlockZ();
        for (int x = blockX - radius; x <= blockX + radius; ++x) {
            for (int y = blockY - radius; y <= blockY + radius; ++y) {
                for (int z = blockZ - radius; z <= blockZ + radius; ++z) {
                    Block block = world.getBlockAt(x, y, z);
                    if (processor.test(block)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}

