package com.minecraftcitiesnetwork.health.configuration;

import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/** The shipped temperature settings, and the band each reading falls in. */
class BundledConfigurationTest {

    @TempDir
    Path folder;

    private Temperature temperature() throws IOException {
        return new PluginConfiguration(new BundledFiles(this.folder, Logger.getLogger("test"))).read().temperature();
    }

    @Test
    void bundledConfigurationDeserializes() throws IOException {
        Temperature temperature = temperature();
        Assertions.assertEquals(17.0D, temperature.defaultTemperature());
        Assertions.assertEquals(10.0D, temperature.coldBelow());
        Assertions.assertEquals(30.0D, temperature.hotAbove());
    }

    @Test
    void anUnknownArmourSlotIsRefused() throws IOException {
        Assertions.assertEquals(1.3D, temperature().armor().get(EquipmentSlot.CHEST));

        Path file = this.folder.resolve("configuration.yml");
        Files.writeString(file, Files.readString(file).replace("CHEST:", "CHESTPLATE:"));
        Assertions.assertThrows(IOException.class, this::temperature);
    }

    @Test
    void bandForClassifiesAgainstTheConfiguredThresholds() throws IOException {
        Temperature temperature = temperature();
        Assertions.assertEquals(Temperature.Band.COLD, temperature.bandFor(9.9D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(10.0D));
        Assertions.assertEquals(Temperature.Band.NORMAL, temperature.bandFor(30.0D));
        Assertions.assertEquals(Temperature.Band.HOT, temperature.bandFor(30.1D));
    }
}
