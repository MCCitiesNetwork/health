package com.minecraftcitiesnetwork.health.bloodstream;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * The arithmetic of bloodstream tracking: doses, decay and blood test readouts.
 */
public final class Bloodstream {

    private Bloodstream() {
    }

    /**
     * Decay one interval, rounding down.
     *
     * @param multiplier between 0 and 1
     */
    public static int decayOnce(int amount, double multiplier) {
        return (int) (amount * multiplier);
    }

    /**
     * Add a dose to a current bloodstream amount, clamping at {@link Integer#MAX_VALUE} to avoid overflow.
     */
    public static int addDose(int current, int dose) {
        return (int) Math.min((long) current + dose, Integer.MAX_VALUE);
    }

    /**
     * Whether a prospective internal amount hits the lethal bonk threshold. No threshold disables bonking
     * entirely.
     */
    public static boolean isBonk(int nextAmount, @Nullable Integer bonkUnits) {
        return bonkUnits != null && nextAmount >= bonkUnits;
    }

    /**
     * Display value for a blood test: internal amount divided by the configured display divisor.
     */
    public static double displayValue(int internalAmount, double displayDivisor) {
        return internalAmount / displayDivisor;
    }

    /**
     * Format a blood test value with two decimal places (e.g. {@code 0.20}).
     */
    @NotNull
    public static String formatDisplayValue(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
