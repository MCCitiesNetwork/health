package com.minecraftcitiesnetwork.health.disease;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    @Test
    void hiddenFilesAreIgnored() throws IOException {
        symptomFile("cough.yml", symptom("cough"));
        symptomFile(".DS_Store", "\u0000\u0001");

        Assertions.assertTrue(load().complete());
    }
}
