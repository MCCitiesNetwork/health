package com.minecraftcitiesnetwork.health.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class UtilsTest {

    @Test
    void formatsDecimalsWithADotRegardlessOfLocale() {
        Assertions.assertEquals("17.5", Utils.format(17.5D));
        Assertions.assertEquals("0", Utils.format(0D));
        Assertions.assertEquals("0.5", Utils.format(0.5D));
        Assertions.assertEquals("-1.25", Utils.format(-1.25D));
    }

    @Test
    void namesAreTitleCasedWordByWord() {
        Assertions.assertEquals("Deep Lukewarm Ocean", Utils.readableName("DEEP_LUKEWARM_OCEAN"));
        Assertions.assertEquals("Swamp", Utils.readableName("swamp"));
    }
}
