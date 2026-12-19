package com.minecraftcitiesnetwork.health.utils;

import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.Component;
import java.util.Collection;
import java.text.DecimalFormatSymbols;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class Utils {

    private Utils() {
        throw new IllegalStateException("Static Utils class cannot be instantiated");
    }

    /** @throws IllegalArgumentException naming {@code setting} if {@code percent} is not from 0 to 100 */
    public static void requirePercent(double percent, @NotNull String setting) {
        if (!(percent >= 0 && percent <= 100)) {
            throw new IllegalArgumentException(setting + " must be from 0 to 100, not " + percent);
        }
    }

    public static boolean shouldRollPercent(double chance) {
        return ThreadLocalRandom.current().nextDouble(100) < chance;
    }

    /** Turns a constant such as {@code DEEP_OCEAN} into {@code Deep Ocean}. */
    @NotNull
    public static String readableName(@NotNull String constant) {
        return Arrays.stream(constant.toLowerCase(Locale.ROOT).split("_"))
                .filter(word -> !word.isEmpty())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    /** At most two decimals, with a dot whatever the server's language. */
    @NotNull
    public static String format(double d) {
        // Not shared: a DecimalFormat is not thread-safe, and a reload formats on the database thread.
        return new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(d);
    }

    @NotNull
    public static Component commaSeparated(@NotNull Collection<? extends Component> components) {
        return Component.join(JoinConfiguration.commas(true), components);
    }
}
