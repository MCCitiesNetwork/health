package com.minecraftcitiesnetwork.health;

import org.bukkit.plugin.java.JavaPlugin;
import com.minecraftcitiesnetwork.health.configuration.DevDummyDataYaml;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.Database;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.listener.PlayerListener;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.localization.MessageDefinitions;
import com.minecraftcitiesnetwork.health.localization.MessagesYamlLoader;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.PluginRootConfig;
import com.minecraftcitiesnetwork.health.manager.impl.BloodstreamManager;
import com.minecraftcitiesnetwork.health.manager.impl.CommandManager;
import com.minecraftcitiesnetwork.health.manager.impl.ConfigurationManager;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.EssentialsManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlaceholderManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.manager.impl.WashBasinManager;
import com.minecraftcitiesnetwork.health.player.PlayerFactory;
import com.minecraftcitiesnetwork.health.player.SimplePlayerFactory;
import com.minecraftcitiesnetwork.health.temperature.TemperatureModifiers;
import com.minecraftcitiesnetwork.health.utils.ExecutorUtil;
import org.jetbrains.annotations.NotNull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class DiseasePlugin extends JavaPlugin {

    private static final Duration SHUTDOWN_TIMEOUT = Duration.ofSeconds(30);

    private ExecutorUtil executorUtil;

    private Database database;
    private BlockDatabaseAdapter blockDatabaseAdapter;
    private PlayerDatabaseAdapter playerDatabaseAdapter;
    private PlayerManager playerManager;

    private ConfigurationManager configurationManager;
    private CommandManager commandManager;
    private DiseaseManager diseaseManager;
    private EssentialsManager essentialsManager;
    private PlaceholderManager placeholderManager;
    private WashBasinManager washBasinManager;
    private BloodstreamManager bloodstreamManager;
    private MessageContainer messageContainer;
    private PluginConfiguration pluginConfiguration;

    private List<IManager> managers;

    private ReloadPipeline<PluginState> reloadPipeline;

    private void openDatabase() throws IOException, SQLException {
        String jdbcUrl = databaseJdbcUrl();
        SqliteSchemaMigrator.migrate(
                jdbcUrl,
                Path.of("sql/migrations"),
                SqliteSchemaMigrator.defaultMigrations(),
                getLogger()
        );
        this.database = new SqliteDatabase(jdbcUrl);
        this.blockDatabaseAdapter = new BlockDatabaseAdapter(this.database);
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.database, getLogger());
    }

    private void loadManagers() {
        this.pluginConfiguration = new PluginConfiguration();
        this.configurationManager = new ConfigurationManager(this.pluginConfiguration);
        this.configurationManager.load(this);

        TemperatureModifiers temperatureModifiers = new TemperatureModifiers(this, this.pluginConfiguration);

        this.essentialsManager = new EssentialsManager();
        this.essentialsManager.load(this);

        this.playerManager = new PlayerManager(this, this.executorUtil, this.playerDatabaseAdapter,
                this.pluginConfiguration, temperatureModifiers, this.essentialsManager);
        this.playerManager.load(this);

        this.diseaseManager = new DiseaseManager(getLogger(), getDataFolder(), this.playerManager, this.messageContainer,
                this.pluginConfiguration, getServer());
        this.diseaseManager.load(this);

        this.washBasinManager = new WashBasinManager(this.executorUtil, this.blockDatabaseAdapter, this.playerManager,
                this.messageContainer);
        this.washBasinManager.load(this);

        this.bloodstreamManager = new BloodstreamManager(
                this.playerManager,
                this.diseaseManager.treatmentRegistry(),
                this.pluginConfiguration
        );
        this.bloodstreamManager.load(this);

        this.placeholderManager = new PlaceholderManager(this.playerManager, this.messageContainer, this.pluginConfiguration);
        this.placeholderManager.load(this);

        this.commandManager = new CommandManager(
                this,
                this.executorUtil,
                this.playerManager,
                this.diseaseManager,
                this.washBasinManager,
                this.messageContainer
        );
        this.commandManager.load(this);

        this.managers = List.of(
                this.configurationManager,
                this.essentialsManager,
                this.playerManager,
                this.diseaseManager,
                this.commandManager,
                this.placeholderManager,
                this.washBasinManager,
                this.bloodstreamManager);
    }

    private void updateDatabaseModel(@NotNull LoadedModels models) {
        try {
            this.playerDatabaseAdapter.updateDiseases(models.diseases());
            this.playerDatabaseAdapter.updateSymptoms(models.symptoms());
            this.playerDatabaseAdapter.updateTreatments(models.treatments());
            this.playerDatabaseAdapter.updateVaccines(models.vaccines());
        } catch (RuntimeException ex) {
            getLogger().log(Level.SEVERE, "Failed to update database to latest game model data!", ex);
        }
    }

    @Override
    public void onEnable() {
        try {
            start();
        } catch (IOException | SQLException | RuntimeException ex) {
            getLogger().log(Level.SEVERE, "Health could not start; disabling.", ex);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private void start() throws IOException, SQLException {
        initDataFolder();
        this.messageContainer = loadMessages();
        openDatabase();
        this.executorUtil = new ExecutorUtil(this);
        this.reloadPipeline = new ReloadPipeline<>(this::loadState, this::applyState,
                this.executorUtil.asyncExecutor(), this.executorUtil::runSync, getLogger());
        loadManagers();
        updateDatabaseModel(this.diseaseManager.loadedModels());
        PlayerFactory playerFactory = new SimplePlayerFactory(this,
                this.diseaseManager,
                this.playerManager,
                this.messageContainer);
        this.playerManager.setPlayerFactory(playerFactory);
        saveDummyData();
        loadDummyData();
        new PlayerListener(this, this.playerManager);
    }

    @Override
    public void onDisable() {
        // Queued saves are older than what the managers are about to write, so they have to land first.
        if (this.executorUtil != null) {
            this.executorUtil.close(SHUTDOWN_TIMEOUT);
        }
        if (this.managers != null) {
            for (IManager manager : this.managers) {
                try {
                    manager.unload();
                } catch (RuntimeException ex) {
                    getLogger().log(Level.SEVERE, "Failed to unload " + manager.getClass().getSimpleName(), ex);
                }
            }
        }
        if (this.database != null) {
            this.database.close();
        }
    }

    /** Re-reads every file. On any failure the returned future fails and everything stays as it was. */
    @NotNull
    public CompletableFuture<Void> reload() {
        getLogger().info("Reloading Health");
        return this.reloadPipeline.run();
    }

    @NotNull
    private PluginState loadState() throws IOException {
        MessageDefinitions messages = loadMessageDefinitions();
        PluginRootConfig configuration = this.pluginConfiguration.read();
        LoadedModels models = this.diseaseManager.modelLoader().load();
        if (!models.complete()) {
            throw new IOException("Some disease, symptom, treatment or vaccine files did not load; "
                    + "see the warnings above");
        }
        return new PluginState(messages, configuration, models);
    }

    private void applyState(@NotNull PluginState state) {
        this.messageContainer.load(state.messages());
        this.pluginConfiguration.apply(state.configuration());
        this.diseaseManager.apply(state.models());
        this.executorUtil.runAsync(() -> updateDatabaseModel(state.models()));
        this.playerManager.reload(this);
        this.commandManager.reload(this);
        this.washBasinManager.reload(this);
        this.bloodstreamManager.reload(this);
        this.placeholderManager.reload(this);
        this.essentialsManager.reload(this);
        getLogger().info("Reload complete!");
    }

    @NotNull
    private MessageContainer loadMessages() throws IOException {
        MessageContainer container = new MessageContainer();
        container.load(loadMessageDefinitions());
        return container;
    }

    /** Loads the data folder's {@code messages.yml} over the bundled copy, which supplies absent keys. */
    @NotNull
    private MessageDefinitions loadMessageDefinitions() throws IOException {
        Path path = resourceYamlPath("messages");
        try (InputStream defaults = getResource("messages.yml")) {
            return MessagesYamlLoader.load(path, defaults);
        }
    }

    private void loadDummyData() {
        DevDummyDataYaml.loadExamples(new File(getDataFolder(), "dummy-input.yml"), getLogger());
    }

    private void saveDummyData() {
        DevDummyDataYaml.saveTemplates(
                new File(getDataFolder(), "dummy-data.yml"),
                DummyData.generateDiseaseData(),
                DummyData.generateSymptomData(),
                DummyData.generateItemTreatmentData(),
                DummyData.generateVaccineData(),
                getLogger());
    }

    private void initDataFolder() throws IOException {
        File dataFolder = getDataFolder();
        if (!dataFolder.isDirectory()) {
            Files.createDirectories(dataFolder.toPath());
        }
    }

    /**
     * Ensures {@code resourceName.yml} exists in the data folder (copy from jar) and returns its path.
     */
    @NotNull
    private Path resourceYamlPath(@NotNull String resourceName) throws IOException {
        String fileName = resourceName + ".yml";
        File file = new File(getDataFolder(), fileName);
        if (!file.exists()) {
            try (FileOutputStream fileOutputStream = new FileOutputStream(file);
                 InputStream inputStream = getResource(fileName)) {
                if (inputStream == null) {
                    getLogger().severe("Failed to copy default resource: " + fileName);
                } else {
                    inputStream.transferTo(fileOutputStream);
                }
            }
        }
        return file.toPath();
    }

    /**
     * SQLite file in the plugin data folder ({@code database.db}).
     */
    @NotNull
    private String databaseJdbcUrl() {
        return "jdbc:sqlite:" + new File(getDataFolder(), "database.db").getAbsolutePath();
    }
}

