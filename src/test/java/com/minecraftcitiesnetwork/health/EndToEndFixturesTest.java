package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.disease.GameModelLoader;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Logger;

/** The end-to-end server's model files must load, or its specs fail for the wrong reason. */
class EndToEndFixturesTest {

    @BeforeEach
    void startServer() {
        MockBukkit.mock();
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void everyFixtureModelLoads() throws IOException {
        Path fixtures = Path.of("src/test/e2e/fixtures/server/plugins/Health");

        LoadedModels models = new GameModelLoader(fixtures, Logger.getLogger("test")).load();

        Assertions.assertTrue(models.diseases().complete() && models.symptoms().complete()
                && models.treatments().complete() && models.vaccines().complete());
        Assertions.assertEquals(12, models.diseases().models().size());
        Assertions.assertEquals(6, models.symptoms().models().size());
        Assertions.assertEquals(4, models.treatments().models().size());
        Assertions.assertEquals(4, models.vaccines().models().size());
    }
}
