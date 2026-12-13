package com.minecraftcitiesnetwork.health.utils;

import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;

public class Utils {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    private Utils() {
        throw new IllegalStateException("Static Utils class cannot be instantiated");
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

    public static String toTitleCase(@NotNull String text) {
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
}
