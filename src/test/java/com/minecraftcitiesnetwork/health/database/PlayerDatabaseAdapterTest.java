package com.minecraftcitiesnetwork.health.database;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.LoadedModels.Category;
import com.minecraftcitiesnetwork.health.disease.MockInfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.utils.registry.SimpleRegistry;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

class PlayerDatabaseAdapterTest extends AbstractSqliteDatabaseTest {

    private static final Logger LOGGER = Logger.getLogger(PlayerDatabaseAdapterTest.class.getName());

    @TempDir
    private static Path sharedDbDir;

    @BeforeAll
    static void initDatabaseFile() throws SQLException {
        prepareDatabase(sharedDbDir, "integration.sqlite");
    }

    private static void sync(PlayerDatabaseAdapter adapter, List<Disease> diseases, List<Symptom> symptoms,
                             List<Treatment> treatments, List<Vaccine> vaccines) {
        adapter.syncModels(new LoadedModels(new Category<>(symptoms, true), new Category<>(diseases, true),
                new Category<>(treatments, true), new Category<>(vaccines, true)));
    }

    private record TestModels(Disease disease, Symptom symptom, Vaccine vaccine) {
    }

    private static TestModels testModels() {
        SimpleRegistry<Symptom> symptomRegistry = new SimpleRegistry<>("symptoms");
        Symptom sniffles = new Symptom(new SymptomModelData(
                "sniffles",
                Component.text("Sniffles"),
                Component.text("msg"),
                List.of(),
                List.of()
        ));
        symptomRegistry.register(sniffles);

        InfectionData infectionData = new InfectionData(100, null, List.of(new MockInfectionCriteriaData(false)));
        DiseaseModelData diseaseModel = new DiseaseModelData(
                "cold",
                Component.text("Cold"),
                Component.text("desc"),
                Component.text("cure"),
                Component.text("infect"),
                infectionData,
                null,
                Collections.emptyList()
        );
        Disease cold = new Disease(symptomRegistry, diseaseModel);

        SimpleRegistry<Disease> diseaseRegistry = new SimpleRegistry<>("diseases");
        diseaseRegistry.register(cold);

        Vaccine vaccine = new Vaccine(
                diseaseRegistry,
                new VaccineModelData(
                        "covax",
                        Component.text("Covax"),
                        "nexo-test",
                        true,
                        true,
                        Collections.emptyList(),
                        100.0,
                        Duration.ofHours(1)
                )
        );
        return new TestModels(cold, sniffles, vaccine);
    }

    @Test
    void unknownPlayerIsEmpty() {
        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            PlayerData data = adapter.getPlayerData(UUID.randomUUID());
            Assertions.assertTrue(data.diseaseData().isEmpty());
            Assertions.assertTrue(data.treatmentData().isEmpty());
            Assertions.assertTrue(data.vaccines().isEmpty());
        }
    }

    @Test
    void saveAndLoadRoundTrip() {
        UUID playerId = UUID.randomUUID();
        TestModels models = testModels();

        Instant expiry = Instant.parse("2026-06-01T12:00:00Z");

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of(models.vaccine()));

            PlayerData written = new PlayerData(playerId);
            written.addDiseaseSymptoms("cold", List.of("sniffles"));
            written.addVaccine(new VaccineRecord("covax", expiry));

            adapter.savePlayerData(written);

            PlayerData read = adapter.getPlayerData(playerId);
            assertEquivalent(written, read);

            adapter.savePlayerData(new PlayerData(playerId));
            PlayerData afterRemove = adapter.getPlayerData(playerId);
            Assertions.assertTrue(afterRemove.diseaseData().isEmpty());
            Assertions.assertTrue(afterRemove.treatmentData().isEmpty());
            Assertions.assertTrue(afterRemove.vaccines().isEmpty());
        }
    }

    private static Treatment testTreatment(String id, SimpleRegistry<Disease> diseases) {
        return new ItemTreatment(
                diseases,
                new ItemTreatmentModelData(
                        id,
                        Component.text(id),
                        "nexo-test",
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList(),
                        true,
                        true,
                        0.7,
                        null,
                        false,
                        Collections.emptyMap()
                )
        );
    }

    @Test
    void bloodstreamRoundTripAndRemoveClears() {
        UUID playerId = UUID.randomUUID();
        SimpleRegistry<Disease> diseaseRegistry = new SimpleRegistry<>("diseases");
        Treatment painkiller = testTreatment("painkiller", diseaseRegistry);
        Treatment antibiotic = testTreatment("antibiotic", diseaseRegistry);

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(), List.of(), List.of(painkiller, antibiotic), List.of());

            PlayerData written = new PlayerData(playerId);
            written.setBloodstreamLevel("painkiller", 10);
            written.setBloodstreamLevel("antibiotic", 3);
            adapter.savePlayerData(written);

            PlayerData read = adapter.getPlayerData(playerId);
            Assertions.assertEquals(Map.of("painkiller", 10, "antibiotic", 3), read.bloodstream());

            adapter.savePlayerData(new PlayerData(playerId));
            PlayerData afterRemove = adapter.getPlayerData(playerId);
            Assertions.assertTrue(afterRemove.bloodstream().isEmpty());
        }
    }

    @Test
    void aRowForARemovedModelDoesNotStopOtherPlayersSaving() {
        TestModels models = testModels();
        PlayerData healthy = new PlayerData(UUID.randomUUID());
        healthy.addDiseaseSymptoms("cold", List.of("sniffles"));
        PlayerData stale = new PlayerData(UUID.randomUUID());
        stale.addDiseaseSymptoms("gone", List.of("sniffles"));

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of());

            adapter.savePlayerData(List.of(stale, healthy));

            assertEquivalent(healthy, adapter.getPlayerData(healthy.uuid()));
        }
    }

    @Test
    void aFailedWriteIsUndoneAndTheOtherPlayersAreStillSaved() throws SQLException {
        TestModels models = testModels();
        PlayerData failing = new PlayerData(UUID.randomUUID());
        failing.addDiseaseSymptoms("cold", List.of("sniffles"));
        PlayerData healthy = new PlayerData(UUID.randomUUID());
        healthy.addDiseaseSymptoms("cold", List.of("sniffles"));
        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()),
                    List.of(testTreatment("syrup", new SimpleRegistry<>("diseases"))), List.of());
            adapter.savePlayerData(failing);

            failing.setBloodstreamLevel("syrup", 5);
            execute("CREATE TRIGGER fail BEFORE INSERT ON PlayerBloodstream BEGIN SELECT RAISE(ABORT, 'no'); END");
            try {
                adapter.savePlayerData(List.of(failing, healthy));
            } finally {
                execute("DROP TRIGGER fail");
            }

            Assertions.assertEquals(Set.of("cold"), adapter.getPlayerData(failing.uuid()).diseaseData().keySet());
            assertEquivalent(healthy, adapter.getPlayerData(healthy.uuid()));
        }
    }

    private void execute(String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(SqliteSharedDatabaseSupport.jdbcUrl(dbFile));
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    @Test
    void aPlayerKeepsKnownRowsWhenOneModelIsUnknown() {
        TestModels models = testModels();
        UUID playerId = UUID.randomUUID();
        PlayerData data = new PlayerData(playerId);
        data.addDiseaseSymptoms("cold", List.of("sniffles"));
        data.addDiseaseSymptoms("gone", List.of("sniffles"));
        data.setBloodstreamLevel("gone-treatment", 5);

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of());

            adapter.savePlayerData(data);

            Assertions.assertEquals(Set.of("cold"), adapter.getPlayerData(playerId).diseaseData().keySet());
        }
    }

    @Test
    void anIncompleteCategoryKeepsStoredRows() {
        TestModels models = testModels();
        PlayerData infected = new PlayerData(UUID.randomUUID());
        infected.addDiseaseSymptoms("cold", List.of("sniffles"));

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of());
            adapter.savePlayerData(infected);

            adapter.syncModels(new LoadedModels(new Category<>(List.of(), true),
                    new Category<>(List.of(disease("flu")), false), new Category<>(List.of(), true),
                    new Category<>(List.of(), true)));

            Assertions.assertEquals(Set.of("cold"), adapter.getPlayerData(infected.uuid()).diseaseData().keySet());
        }
    }

    @Test
    void aCompleteCategoryRemovesADeletedModel() {
        TestModels models = testModels();
        PlayerData infected = new PlayerData(UUID.randomUUID());
        infected.addDiseaseSymptoms("cold", List.of("sniffles"));

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of());
            adapter.savePlayerData(infected);

            sync(adapter, List.of(disease("flu")), List.of(), List.of(), List.of());

            Assertions.assertEquals(Set.of(), adapter.getPlayerData(infected.uuid()).diseaseData().keySet());
        }
    }

    private static Disease disease(String id) {
        return new Disease(new SimpleRegistry<>("symptoms"), new DiseaseModelData(id, Component.text(id),
                Component.text("desc"), Component.text("cure"), Component.text("infect"),
                new InfectionData(100, null, List.of(new MockInfectionCriteriaData(false))), null,
                Collections.emptyList()));
    }

    @Test
    void reopenReadsPreviouslyWrittenData() {
        UUID playerId = UUID.randomUUID();
        TestModels models = testModels();

        PlayerData written = new PlayerData(playerId);
        written.addDiseaseSymptoms("cold", List.of("sniffles"));

        try (SqliteDatabase database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(database, LOGGER);
            sync(adapter, List.of(models.disease()), List.of(models.symptom()), List.of(), List.of(models.vaccine()));
            adapter.savePlayerData(written);
        }

        try (SqliteDatabase reopened = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(dbFile))) {
            PlayerDatabaseAdapter adapter = new PlayerDatabaseAdapter(reopened, LOGGER);
            assertEquivalent(written, adapter.getPlayerData(playerId));
        }
    }

    private static void assertEquivalent(PlayerData expected, PlayerData actual) {
        Assertions.assertEquals(expected.uuid(), actual.uuid());
        Assertions.assertEquals(expected.diseaseData().size(), actual.diseaseData().size());
        for (Map.Entry<String, SymptomHolderData> entry : expected.diseaseData().entrySet()) {
            SymptomHolderData actualHolder = actual.diseaseData().get(entry.getKey());
            Assertions.assertNotNull(actualHolder, "missing disease " + entry.getKey());
            Assertions.assertEquals(entry.getValue().symptoms(), actualHolder.symptoms());
        }
        Assertions.assertEquals(expected.treatmentData().size(), actual.treatmentData().size());
        for (Map.Entry<String, SymptomHolderData> entry : expected.treatmentData().entrySet()) {
            SymptomHolderData actualHolder = actual.treatmentData().get(entry.getKey());
            Assertions.assertNotNull(actualHolder, "missing treatment " + entry.getKey());
            Assertions.assertEquals(entry.getValue().symptoms(), actualHolder.symptoms());
        }
        Assertions.assertEquals(expected.vaccines().size(), actual.vaccines().size());
        for (Map.Entry<String, VaccineRecord> entry : expected.vaccines().entrySet()) {
            VaccineRecord actualRecord = actual.vaccines().get(entry.getKey());
            Assertions.assertNotNull(actualRecord);
            Assertions.assertEquals(entry.getValue().vaccineId(), actualRecord.vaccineId());
            Assertions.assertEquals(entry.getValue().protectionExpiry(), actualRecord.protectionExpiry());
        }
    }
}
