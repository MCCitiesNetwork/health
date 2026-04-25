package com.minecraftcitiesnetwork.health.bloodstream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

class BloodstreamTest {

    /**
     * Matches the worked example from the design spec: Treatment A starts at 10 with TRM 0.7 and decays to
     * {@code 10, 7, 4, 2, 1, 0}.
     */
    @Test
    void decayMatchesSpecExample() {
        List<Integer> sequence = new ArrayList<>();
        int current = 10;
        sequence.add(current);
        for (int i = 0; i < 5; i++) {
            current = Bloodstream.decayOnce(current, 0.7);
            sequence.add(current);
        }
        Assertions.assertEquals(List.of(10, 7, 4, 2, 1, 0), sequence);
    }

    @Test
    void decayClampsMultiplierRange() {
        Assertions.assertEquals(10, Bloodstream.decayOnce(10, 1.5));
        Assertions.assertEquals(0, Bloodstream.decayOnce(10, -0.2));
    }

    @Test
    void decayOfZeroStaysZero() {
        Assertions.assertEquals(0, Bloodstream.decayOnce(0, 0.5));
    }

    @Test
    void displayValueMatchesSpecScaling() {
        Assertions.assertEquals("0.20", Bloodstream.formatDisplayValue(Bloodstream.displayValue(10, 50.0)));
        Assertions.assertEquals("0.14", Bloodstream.formatDisplayValue(Bloodstream.displayValue(7, 50.0)));
        Assertions.assertEquals("0.00", Bloodstream.formatDisplayValue(Bloodstream.displayValue(0, 50.0)));
    }

    @Test
    void addDoseAccumulatesAndClampsNegatives() {
        Assertions.assertEquals(10, Bloodstream.addDose(0, 10));
        Assertions.assertEquals(40, Bloodstream.addDose(30, 10));
        Assertions.assertEquals(10, Bloodstream.addDose(-5, 10));
        Assertions.assertEquals(30, Bloodstream.addDose(30, -5));
    }

    @Test
    void addDoseClampsAtIntMaxOnOverflow() {
        Assertions.assertEquals(Integer.MAX_VALUE, Bloodstream.addDose(Integer.MAX_VALUE, 10));
        Assertions.assertEquals(Integer.MAX_VALUE, Bloodstream.addDose(Integer.MAX_VALUE - 5, 10));
    }

    @Test
    void isBonkTriggersAtOrAboveThreshold() {
        Assertions.assertFalse(Bloodstream.isBonk(49, OptionalInt.of(50)));
        Assertions.assertTrue(Bloodstream.isBonk(50, OptionalInt.of(50)));
        Assertions.assertTrue(Bloodstream.isBonk(60, OptionalInt.of(50)));
    }

    @Test
    void isBonkDisabledWhenThresholdEmpty() {
        Assertions.assertFalse(Bloodstream.isBonk(Integer.MAX_VALUE, OptionalInt.empty()));
    }
}
