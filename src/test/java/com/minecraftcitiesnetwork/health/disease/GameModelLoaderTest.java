package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestLoggers;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

class GameModelLoaderTest {

    @TempDir
    Path dataFolder;

    private LoadedModels load() throws IOException {
        return new GameModelLoader(this.dataFolder, Logger.getLogger("test")).load();
    }

    private void symptomFile(String fileName, String content) throws IOException {
        Path folder = Files.createDirectories(this.dataFolder.resolve("symptoms"));
        Files.writeString(folder.resolve(fileName), content);
    }

    private static String symptom(String id) {
        return "id: " + id + "\nname: Name\nsymptom-message: Message\nactions: []\nsounds: []\n";
    }

    @Test
    void validFilesLoadAndMayBePruned() throws IOException {
        symptomFile("cough.yml", symptom("cough"));

        LoadedModels models = load();

        Assertions.assertEquals(List.of("cough"), models.symptoms().models().stream().map(Symptom::id).toList());
        Assertions.assertTrue(models.symptoms().safeToPrune());
        Assertions.assertTrue(models.complete());
    }

    @Test
    void aBrokenFileMarksItsCategoryIncompleteButKeepsTheValidOnes() throws IOException {
        symptomFile("cough.yml", symptom("cough"));
        symptomFile("broken.yml", "id: [unclosed\n  name: :");

        LoadedModels models = load();

        Assertions.assertEquals(List.of("cough"), models.symptoms().models().stream().map(Symptom::id).toList());
        Assertions.assertFalse(models.symptoms().safeToPrune());
        Assertions.assertFalse(models.complete());
    }

    @Test
    void aDuplicateIdMarksItsCategoryIncomplete() throws IOException {
        symptomFile("a.yml", symptom("cough"));
        symptomFile("b.yml", symptom("cough"));

        LoadedModels models = load();

        Assertions.assertEquals(1, models.symptoms().models().size());
        Assertions.assertFalse(models.symptoms().complete());
    }

    @Test
    void aMissingFolderIsNotAFailureButIsNotSafeToPrune() throws IOException {
        LoadedModels models = load();

        Assertions.assertTrue(models.complete());
        Assertions.assertFalse(models.symptoms().safeToPrune());
    }

    private void diseaseFile(String infectionChance) throws IOException {
        diseaseFile(infectionChance, "[]", "");
    }

    private void diseaseFile(String infectionChance, String criteria, String more) throws IOException {
        Path folder = Files.createDirectories(this.dataFolder.resolve("diseases"));
        Files.writeString(folder.resolve("flu.yml"), """
                id: flu
                name: Flu
                description: Description
                cure-message: Cured
                infection-message: Infected
                infection-data:
                  infection-chance-percent: %s
                  infection-criterion: %s
                symptoms: []
                %s
                """.formatted(infectionChance, criteria, more));
    }

    @Test
    void anOmittedCheckIntervalTakesItsDefault() throws IOException {
        diseaseFile("100");

        LoadedModels models = load();

        Assertions.assertTrue(models.complete());
        Assertions.assertEquals(InfectionData.DEFAULT_CHECK_INTERVAL,
                models.diseases().models().iterator().next().data().infectionData().checkInterval());
    }

    @Test
    void aPercentageOutOfRangeIsRefusedWhenTheFileLoads() throws IOException {
        diseaseFile("100.5");

        Assertions.assertFalse(load().diseases().safeToPrune());
    }

    @Test
    void aNegativeSpreadRangeIsRefusedWhenTheFileLoads() throws IOException {
        diseaseFile("100", "[]", "transmission-data: {infection-rate-percent: 5, radius: -3}");
        Assertions.assertFalse(load().complete());

        diseaseFile("100", "[]", "transmission-data: {infection-rate-percent: 5, radius: 3}");
        Assertions.assertTrue(load().complete());
    }

    @Test
    void aTemperatureCriterionNeedsItsTemperature() throws IOException {
        diseaseFile("100", "[{type: TEMPERATURE, operator: '>='}]", "");
        Assertions.assertFalse(load().complete());

        diseaseFile("100", "[{type: TEMPERATURE, operator: '>=', temperature: 0}]", "");
        Assertions.assertTrue(load().complete());
    }

    @Test
    void aReferenceToAnUnknownModelIsNamedButNotAFailure() throws IOException {
        Files.writeString(Files.createDirectories(this.dataFolder.resolve("treatments")).resolve("syrup.yml"), """
                id: syrup
                name: Syrup
                nexo-id: syrup
                curable-diseases: [flue]
                side-effects:
                - symptom-id: caugh
                  duration: 1s
                  cause: UNAVOIDABLE
                """);
        List<String> logged = new ArrayList<>();

        LoadedModels models = new GameModelLoader(this.dataFolder, TestLoggers.loggingTo(logged)).load();

        Assertions.assertTrue(models.treatments().complete());
        Assertions.assertTrue(logged.containsAll(List.of("treatments/syrup.yml names an unknown disease 'flue'",
                "treatments/syrup.yml names an unknown symptom 'caugh'")), logged.toString());
    }

    @Test
    void hiddenFilesAreIgnored() throws IOException {
        symptomFile("cough.yml", symptom("cough"));
        symptomFile(".DS_Store", "\u0000\u0001");

        Assertions.assertTrue(load().complete());
    }

    @Test
    void filesThatAreNotYamlAreIgnored() throws IOException {
        symptomFile("cough.yml", symptom("cough"));
        symptomFile("cough.yml.bak", symptom("cough"));
        symptomFile("readme.txt", "Symptoms go here.");

        LoadedModels models = load();

        Assertions.assertTrue(models.complete());
        Assertions.assertEquals(List.of("cough"), models.symptoms().models().stream().map(Symptom::id).toList());
    }

    @Test
    void yamlFilesLoadWhateverTheirExtensionsCase() throws IOException {
        symptomFile("cough.yaml", symptom("cough"));
        symptomFile("fever.YML", symptom("fever"));

        LoadedModels models = load();

        Assertions.assertEquals(List.of("cough", "fever"),
                models.symptoms().models().stream().map(Symptom::id).sorted().toList());
    }
}
