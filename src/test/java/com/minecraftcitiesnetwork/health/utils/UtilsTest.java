package com.minecraftcitiesnetwork.health.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class UtilsTest {

    @Test
    void formatsDecimalsWithADotRegardlessOfLocale() {
        Assertions.assertEquals("17.5", Utils.format(17.5D));
        Assertions.assertEquals("0", Utils.format(0D));
        Assertions.assertEquals("-1.25", Utils.format(-1.25D));
    }

    @Test
    void titleCasesEachWord() {
        Assertions.assertEquals("Deep Lukewarm Ocean", Utils.toTitleCase("deep lukewarm ocean"));
        Assertions.assertEquals("Swamp", Utils.toTitleCase("swamp"));
    }
}
