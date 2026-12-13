package com.minecraftcitiesnetwork.health;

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
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.temperature.TemperatureModifiers;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.EssentialsManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.manager.impl.WashBasinManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.player.PlayerFactory;
import com.minecraftcitiesnetwork.health.player.SimplePlayerFactory;
import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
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

public final class TestState {

    private final ServerMock serverMock;
    private final DatabaseExecutor databaseExecutor;
    private final Executor mainThreadExecutor;
    private final Path tempDbFile;
    private final SqliteDatabase database;
    private final PlayerDatabaseAdapter playerDatabaseAdapter;
    private final BlockDatabaseAdapter blockDatabaseAdapter;
    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;
    private final WashBasinManager washBasinManager;
    private final MessageContainer messageContainer;
    private final Plugin plugin;
    private final PlayerFactory playerFactory;

    public TestState() {
        this.serverMock = MockBukkit.mock();
        this.plugin = MockBukkit.createMockPlugin();
        this.databaseExecutor = new DatabaseExecutor(this.plugin.getLogger());
        this.mainThreadExecutor = work -> this.serverMock.getScheduler().runTask(this.plugin, work);
        try {
            this.tempDbFile = Files.createTempFile("health-test-", ".sqlite");
            String jdbcUrl = "jdbc:sqlite:" + this.tempDbFile.toAbsolutePath();
            SqliteSchemaMigrator.migrate(
                    jdbcUrl,
                    Path.of("sql/migrations"),
                    SqliteSchemaMigrator.defaultMigrations(),
                    this.plugin.getLogger()
            );
            this.database = new SqliteDatabase(jdbcUrl);
        } catch (IOException | SQLException ex) {
            throw new RuntimeException("Failed to initialize test database", ex);
        }
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.database, this.plugin.getLogger());
        this.blockDatabaseAdapter = new BlockDatabaseAdapter(this.database);
        this.messageContainer = new MessageContainer();
        PluginConfiguration pluginConfiguration = new PluginConfiguration();
        pluginConfiguration.initialize(this.plugin);
        TemperatureModifiers temperatureModifiers = new TemperatureModifiers(this.plugin, pluginConfiguration);
        EssentialsManager essentialsManager = new EssentialsManager();
        essentialsManager.load(this.plugin);
        this.playerManager = new PlayerManager(this.plugin, this.databaseExecutor, this.mainThreadExecutor, this.playerDatabaseAdapter,
                pluginConfiguration, temperatureModifiers, essentialsManager);
        this.diseaseManager = new DiseaseManager(
                this.plugin.getLogger(),
                new File(this.plugin.getDataFolder(), "test-data"),
                this.playerManager,
                this.messageContainer,
                pluginConfiguration,
                this.serverMock
        );
        this.washBasinManager = new WashBasinManager(this.databaseExecutor, this.mainThreadExecutor, this.blockDatabaseAdapter, this.playerManager,
                this.messageContainer);
        this.playerFactory = new SimplePlayerFactory(this.plugin,
                this.diseaseManager,
                this.playerManager,
                this.messageContainer);
    }

    /** Makes every later query against {@code table} fail, as a damaged database would. */
    public void dropTable(@NotNull String table) {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + this.tempDbFile.toAbsolutePath());
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE " + table);
        } catch (SQLException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Finishes all database work, then runs what it scheduled for the main thread. */
    public void settle() {
        if (!this.databaseExecutor.close(Duration.ofSeconds(5))) {
            throw new IllegalStateException("database work did not finish");
        }
        this.serverMock.getScheduler().performTicks(2);
    }

    public PlayerFactory playerFactory() {
        return this.playerFactory;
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

    public Executor databaseExecutor() {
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

    public WashBasinManager washBasinManager() {
        return washBasinManager;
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

    public OnlinePlayer createOnlinePlayer() {
        PlayerMock player = this.serverMock.addPlayer();
        PlayerData playerData = new PlayerData(player.getUniqueId());
        return new OnlinePlayer(
                this.plugin,
                this.diseaseManager,
                this.playerManager,
                this.messageContainer,
                player,
                playerData
        );
    }
}
