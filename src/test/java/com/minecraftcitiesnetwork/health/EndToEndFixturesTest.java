package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.disease.GameModelLoader;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Logger;

/** The end-to-end server's model files must load, or its specs fail for the wrong reason. */
@ExtendWith(MockBukkitExtension.class)
class EndToEndFixturesTest {

    @Test
    void everyFixtureModelLoads() throws IOException {
        Path fixtures = Path.of("src/test/e2e/fixtures/server/plugins/Health");

        LoadedModels models = new GameModelLoader(fixtures, Logger.getLogger("test")).load();

        Assertions.assertTrue(models.complete());
        // True only of a folder that exists and has models in it.
        Assertions.assertTrue(models.diseases().safeToPrune());
        Assertions.assertTrue(models.symptoms().safeToPrune());
        Assertions.assertTrue(models.treatments().safeToPrune());
        Assertions.assertTrue(models.vaccines().safeToPrune());
    }
}
