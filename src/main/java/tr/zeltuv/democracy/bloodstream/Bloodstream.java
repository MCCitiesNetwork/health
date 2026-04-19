package tr.zeltuv.democracy.bloodstream;

import tr.zeltuv.democracy.disease.ItemTreatment;
import tr.zeltuv.democracy.disease.Treatment;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Pure-logic helpers for bloodstream tracking: per-tick decay, treatment reduction multiplier resolution, and blood
 * test display conversion.
 */
public final class Bloodstream {

    private Bloodstream() {
    }

    /**
     * Decay one interval. Returns {@code floor(amount * multiplier)}, never less than zero.
     */
    public static int decayOnce(int amount, double multiplier) {
        if (amount <= 0) {
            return 0;
        }
        double clamped = multiplier;
        if (clamped < 0.0D) {
            clamped = 0.0D;
        } else if (clamped > 1.0D) {
            clamped = 1.0D;
        }
        int next = (int) Math.floor(amount * clamped);
        return Math.max(next, 0);
    }

    /**
     * Resolve the treatment reduction multiplier for a treatment. Returns {@code null} when the treatment does not
     * configure one, which means it does not participate in the bloodstream at all.
     */
    @Nullable
    public static Double resolveMultiplier(@Nullable Treatment treatment) {
        if (treatment instanceof ItemTreatment itemTreatment) {
            return itemTreatment.data().treatmentReductionMultiplier();
        }
        return null;
    }

    /**
     * Resolve the optional per-treatment lethal bonk threshold. Returns {@code null} when unset or when the
     * treatment does not participate in the bloodstream.
     */
    @Nullable
    public static Integer resolveBonkUnits(@Nullable Treatment treatment) {
        if (treatment instanceof ItemTreatment itemTreatment) {
            return itemTreatment.data().bloodstreamBonkUnits();
        }
        return null;
    }

    /**
     * Add a dose to a current bloodstream amount, clamping at {@link Integer#MAX_VALUE} to avoid overflow.
     */
    public static int addDose(int current, int dose) {
        long sum = (long) Math.max(current, 0) + Math.max(dose, 0);
        return sum > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
    }

    /**
     * Whether a prospective internal amount hits the lethal bonk threshold. A {@code null} threshold disables
     * bonking entirely.
     */
    public static boolean isBonk(int nextAmount, @Nullable Integer bonkUnits) {
        return bonkUnits != null && nextAmount >= bonkUnits;
    }

    /**
     * Display value for a blood test: internal amount divided by the configured display divisor.
     */
    public static double displayValue(int internalAmount, double displayDivisor) {
        if (displayDivisor <= 0) {
            return 0.0D;
        }
        return internalAmount / displayDivisor;
    }

    /**
     * Format a blood test value with two decimal places (e.g. {@code 0.20}).
     */
    @Nonnull
    public static String formatDisplayValue(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }
}
