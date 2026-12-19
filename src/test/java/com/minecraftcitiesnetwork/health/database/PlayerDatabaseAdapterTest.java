package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.LoadedModels.Category;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayerDatabaseAdapterTest extends AbstractDatabaseTest {

    private static final List<Disease> COLD = List.of(TestModels.disease("cold"));
    private static final List<Symptom> SYMPTOMS =
            List.of(TestModels.symptom("sniffles"), TestModels.symptom("fever"));
    private static final List<Treatment> TREATMENTS =
            List.of(TestModels.treatment("painkiller"), TestModels.treatment("antibiotic"));
    private static final List<Vaccine> VACCINES = List.of(TestModels.vaccine("covax"));

    private PlayerDatabaseAdapter adapter;

    @BeforeEach
    void init() {
        this.adapter = adapterFor(this.database);
        sync(COLD);
    }

    private static PlayerDatabaseAdapter adapterFor(SqliteDatabase database) {
        return new PlayerDatabaseAdapter(database, Logger.getLogger("test"));
    }

    private void sync(List<Disease> diseases) {
        this.adapter.syncModels(new LoadedModels(new Category<>(SYMPTOMS, true), new Category<>(diseases, true),
                new Category<>(TREATMENTS, true), new Category<>(VACCINES, true)));
    }

    private static PlayerData playerWith(String... diseases) {
        PlayerData data = new PlayerData(UUID.randomUUID());
        for (String disease : diseases) {
            data.addDiseaseSymptoms(disease, List.of("sniffles"));
        }
        return data;
    }

    @Test
    void unknownPlayerIsEmpty() {
        PlayerData unknown = new PlayerData(UUID.randomUUID());

        assertStored(unknown);
    }

    @Test
    void everyKindOfRecordIsReadBackAndThenCleared() {
        PlayerData written = new PlayerData(UUID.randomUUID());
        written.addDiseaseSymptoms("cold", List.of("sniffles", "fever"));
        written.addTreatmentSymptoms("painkiller", List.of("sniffles", "fever"));
        written.addVaccine(new VaccineRecord("covax", Instant.parse("2026-06-01T12:00:00Z")));
        written.setBloodstreamLevel("painkiller", 10);
        written.setBloodstreamLevel("antibiotic", 3);

        this.adapter.savePlayerData(written);
        assertStored(written);

        PlayerData cleared = new PlayerData(written.uuid());
        this.adapter.savePlayerData(cleared);
        assertStored(cleared);
    }

    @Test
    void aDiseaseWithoutSymptomsIsReadBack() {
        PlayerData written = new PlayerData(UUID.randomUUID());
        written.addDiseaseSymptoms("cold", List.of());

        this.adapter.savePlayerData(written);

        assertStored(written);
    }

    @Test
    void removingASymptomModelDoesNotCureItsDisease() {
        PlayerData written = playerWith("cold");
        this.adapter.savePlayerData(written);

        this.adapter.syncModels(new LoadedModels(new Category<>(List.of(TestModels.symptom("fever")), true),
                new Category<>(COLD, true), new Category<>(TREATMENTS, true), new Category<>(VACCINES, true)));

        Assertions.assertEquals(Map.of("cold", Set.of()), this.adapter.getPlayerData(written.uuid()).diseaseData());
    }

    @Test
    void savingOnePlayerLeavesAnothersRecordsAlone() {
        // Different in every kind of record, so that a row read for the wrong player shows.
        PlayerData first = playerWith("cold");
        first.addTreatmentSymptoms("painkiller", List.of("sniffles"));
        first.addVaccine(new VaccineRecord("covax", Instant.parse("2026-06-01T12:00:00Z")));
        first.setBloodstreamLevel("painkiller", 10);
        PlayerData second = new PlayerData(UUID.randomUUID());
        second.addDiseaseSymptoms("cold", List.of("fever"));
        second.addTreatmentSymptoms("antibiotic", List.of("fever"));
        second.addVaccine(new VaccineRecord("covax", Instant.parse("2027-06-01T12:00:00Z")));
        second.setBloodstreamLevel("antibiotic", 3);

        this.adapter.savePlayerData(List.of(first, second));
        assertStored(first);
        assertStored(second);

        this.adapter.savePlayerData(new PlayerData(first.uuid()));
        assertStored(second);
    }

    @Test
    void aRowForARemovedModelDoesNotStopOtherPlayersSaving() {
        PlayerData stale = playerWith("gone");
        PlayerData healthy = playerWith("cold");

        this.adapter.savePlayerData(List.of(stale, healthy));

        assertStored(healthy);
    }

    @Test
    void aFailedWriteIsUndoneAndTheOtherPlayersAreStillSaved() throws SQLException {
        PlayerData failing = playerWith("cold");
        PlayerData healthy = playerWith("cold");
        this.adapter.savePlayerData(failing);

        failing.setBloodstreamLevel("painkiller", 5);
        TestDatabases.execute(this.databaseFile,
                "CREATE TRIGGER fail BEFORE INSERT ON PlayerBloodstream BEGIN SELECT RAISE(ABORT, 'no'); END");
        this.adapter.savePlayerData(List.of(failing, healthy));

        Assertions.assertEquals(Set.of("cold"), storedDiseases(failing));
        assertStored(healthy);
    }

    @Test
    void aPlayerKeepsKnownRowsWhenOneModelIsUnknown() {
        PlayerData data = playerWith("cold", "gone");
        data.setBloodstreamLevel("gone-treatment", 5);

        this.adapter.savePlayerData(data);

        Assertions.assertEquals(Set.of("cold"), storedDiseases(data));
    }

    @Test
    void anIncompleteCategoryKeepsStoredRows() {
        PlayerData infected = playerWith("cold");
        this.adapter.savePlayerData(infected);

        this.adapter.syncModels(new LoadedModels(new Category<>(List.of(), true),
                new Category<>(List.of(TestModels.disease("flu")), false), new Category<>(List.of(), true),
                new Category<>(List.of(), true)));

        Assertions.assertEquals(Set.of("cold"), storedDiseases(infected));
    }

    @Test
    void aCompleteCategoryRemovesADeletedModel() {
        PlayerData infected = playerWith("cold");
        this.adapter.savePlayerData(infected);

        sync(List.of(TestModels.disease("flu")));

        Assertions.assertEquals(Set.of(), storedDiseases(infected));
    }

    @Test
    void reopenReadsPreviouslyWrittenData() {
        PlayerData written = playerWith("cold");
        this.adapter.savePlayerData(written);
        this.database.close();

        this.database = new SqliteDatabase(this.databaseFile);
        this.adapter = adapterFor(this.database);

        assertStored(written);
    }

    private Set<String> storedDiseases(@NotNull PlayerData player) {
        return this.adapter.getPlayerData(player.uuid()).diseaseData().keySet();
    }

    private void assertStored(@NotNull PlayerData expected) {
        PlayerData actual = this.adapter.getPlayerData(expected.uuid());
        Assertions.assertEquals(expected.uuid(), actual.uuid());
        Assertions.assertEquals(expected.diseaseData(), actual.diseaseData());
        Assertions.assertEquals(expected.treatmentData(), actual.treatmentData());
        Assertions.assertEquals(expected.vaccines(), actual.vaccines());
        Assertions.assertEquals(expected.bloodstream(), actual.bloodstream());
    }
}
