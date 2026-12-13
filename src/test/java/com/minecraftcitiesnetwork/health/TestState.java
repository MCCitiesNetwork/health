package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.disease.TreatmentService;
import com.minecraftcitiesnetwork.health.disease.DisabledRegions;
import com.minecraftcitiesnetwork.health.configuration.BundledFiles;
import com.minecraftcitiesnetwork.health.database.SqliteSharedDatabaseSupport;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.temperature.TemperatureModifiers;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

public final class TestState {

    private final ServerMock serverMock;
    private final DatabaseExecutor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final Path tempDbFile;
    private final SqliteDatabase database;
    private final PlayerDatabaseAdapter playerDatabaseAdapter;
    private final BlockDatabaseAdapter blockDatabaseAdapter;
    private final DiseaseManager diseaseManager;
    private final TreatmentService treatmentService;
    private final PlayerManager playerManager;
    private final PluginConfiguration pluginConfiguration;
    private final MessageContainer messageContainer;
    private final Plugin plugin;

    public TestState() {
        this.serverMock = MockBukkit.mock();
        this.plugin = MockBukkit.createMockPlugin();
        this.pluginConfiguration = new PluginConfiguration(
                new BundledFiles(this.plugin.getDataFolder().toPath(), this.plugin.getLogger()));
        this.databaseExecutor = new DatabaseExecutor(this.plugin.getLogger());
        this.mainThreadExecutor = work -> this.serverMock.getScheduler().runTask(this.plugin, work);
        try {
            this.tempDbFile = Files.createTempFile("health-test-", ".sqlite");
            SqliteSharedDatabaseSupport.createSchema(this.tempDbFile);
            this.pluginConfiguration.apply(this.pluginConfiguration.read());
        } catch (IOException | SQLException ex) {
            throw new IllegalStateException("Failed to initialize the test data folder and database", ex);
        }
        this.database = new SqliteDatabase(SqliteSharedDatabaseSupport.jdbcUrl(this.tempDbFile));
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.database, this.plugin.getLogger());
        this.blockDatabaseAdapter = new BlockDatabaseAdapter(this.database);
        this.messageContainer = new MessageContainer();
        this.diseaseManager = new DiseaseManager();
        this.treatmentService = new TreatmentService(this.diseaseManager, this.pluginConfiguration,
                this.messageContainer, this.serverMock, this.plugin.getLogger());
        this.playerManager = new PlayerManager(this.plugin, this.databaseExecutor, this.mainThreadExecutor,
                this.playerDatabaseAdapter, this.pluginConfiguration, this.diseaseManager,
                new DisabledRegions(this.pluginConfiguration), player -> false);
        this.playerManager.setTemperatureModifiers(TemperatureModifiers.create(
                this.pluginConfiguration.root().temperature(), this.plugin.getLogger()));
    }

    /** Makes every later query against {@code table} fail, as a damaged database would. */
    public void dropTable(@NotNull String table) {
        try (Connection connection = DriverManager.getConnection(SqliteSharedDatabaseSupport.jdbcUrl(this.tempDbFile));
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE " + table);
        } catch (SQLException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Finishes all database work, then runs what it scheduled for the main thread. */
    public void settle() {
        // One thread runs the work in order, so this finishes last.
        this.databaseExecutor.run(() -> { }, "").orTimeout(5, TimeUnit.SECONDS).join();
        this.serverMock.getScheduler().performTicks(2);
    }

    public void teardown() {
        this.databaseExecutor.close(Duration.ofSeconds(5));
        this.database.close();
        try {
            Files.deleteIfExists(this.tempDbFile);
        } catch (IOException ignored) {
            // best-effort cleanup
        }
        MockBukkit.unmock();
    }

    public ServerMock server() {
        return serverMock;
    }

    public DatabaseExecutor databaseExecutor() {
        return databaseExecutor;
    }

    public Executor mainThreadExecutor() {
        return mainThreadExecutor;
    }

    public PlayerDatabaseAdapter playerDatabaseAdapter() {
        return playerDatabaseAdapter;
    }

    public BlockDatabaseAdapter blockDatabaseAdapter() {
        return blockDatabaseAdapter;
    }

    public DiseaseManager diseaseManager() {
        return diseaseManager;
    }

    public PlayerManager playerManager() {
        return playerManager;
    }

    public TreatmentService treatmentService() {
        return treatmentService;
    }

    public PluginConfiguration pluginConfiguration() {
        return pluginConfiguration;
    }

    public MessageContainer messageContainer() {
        return messageContainer;
    }

    public Plugin plugin() {
        return plugin;
    }

    public Disease createDisease(@NotNull @KeyPattern String id,
                                 @NotNull InfectionData infectionData) {
        return createDisease(id, infectionData, null, Collections.emptyList());
    }

    public Disease createDisease(
            @NotNull @KeyPattern String id,
            @NotNull InfectionData infectionData,
            @Nullable TransmissionData transmissionData,
            @NotNull List<SymptomData> symptoms
    ) {
        DiseaseModelData modelData = new DiseaseModelData(
                id,
                Component.text(id),
                Component.text("description"),
                Component.text("cure-message"),
                Component.text("infection-message"),
                infectionData,
                transmissionData,
                symptoms
        );
        return new Disease(
                this.diseaseManager.symptomRegistry(),
                modelData
        );
    }

    public Vaccine createVaccine(@NotNull @KeyPattern String id,
                                 @NotNull List<String> protectedDiseases,
                                 double protectionRatePercent,
                                 @NotNull Duration protectionLength) {
        VaccineModelData modelData = new VaccineModelData(
                id,
                Component.text(id),
                "null-id",
                true,
                true,
                protectedDiseases,
                protectionRatePercent,
                protectionLength
        );
        return new Vaccine(this.diseaseManager.diseaseRegistry(), modelData);
    }

    /** A player whose records have loaded, as after a real join. */
    public OnlinePlayer joinedPlayer() {
        PlayerMock player = this.serverMock.addPlayer();
        this.playerManager.loadUser(player.getUniqueId());
        settle();
        return this.playerManager.getOnlinePlayer(player);
    }

    /** A player the {@link PlayerManager} does not know. */
    public OnlinePlayer createOnlinePlayer() {
        PlayerMock player = this.serverMock.addPlayer();
        PlayerData playerData = new PlayerData(player.getUniqueId());
        return new OnlinePlayer(
                this.plugin,
                this.diseaseManager,
                this.playerManager,
                player,
                playerData
        );
    }
}
