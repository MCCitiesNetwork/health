package com.minecraftcitiesnetwork.health;

import org.bukkit.plugin.java.JavaPlugin;
import com.minecraftcitiesnetwork.health.configuration.DevDummyDataYaml;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.Database;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.listener.PlayerListener;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.localization.MessageDefinitions;
import com.minecraftcitiesnetwork.health.localization.MessagesYamlLoader;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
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
import javax.annotation.Nonnull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DiseasePlugin extends JavaPlugin {

    private final ExecutorUtil executorUtil = new ExecutorUtil(this);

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

    private CompletableFuture<Void> reloadTask;

    @Override
    public void onLoad() {
        try {
            initDataFolder();
            this.messageContainer = loadMessages();
        } catch (IOException ex) {
            ex.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        try {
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
        } catch (IOException | SQLException ex) {
            getLogger().severe("Failed to load databases!");
            ex.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
        }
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

        this.washBasinManager = new WashBasinManager(this.blockDatabaseAdapter, this.playerManager,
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

    private void updateDatabaseModel() {
        Collection<Disease> diseases = this.diseaseManager.diseaseRegistry().values();
        Collection<Symptom> symptoms = this.diseaseManager.symptomRegistry().values();
        Collection<Treatment> treatments = this.diseaseManager.treatmentRegistry().values();
        Collection<Vaccine> vaccines = this.diseaseManager.vaccineRegistry().values();
        try {
            this.playerDatabaseAdapter.updateDiseases(diseases);
            this.playerDatabaseAdapter.updateSymptoms(symptoms);
            this.playerDatabaseAdapter.updateTreatments(treatments);
            this.playerDatabaseAdapter.updateVaccines(vaccines);
        } catch (RuntimeException ex) {
            getLogger().severe("Failed to update database to latest game model data!");
            ex.printStackTrace();
        }
    }

    @Override
    public void onEnable() {
        loadManagers();
        updateDatabaseModel();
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
        if (this.managers != null) {
            for (IManager manager : this.managers) {
                manager.unload();
            }
        }
        if (this.database != null) {
            this.database.close();
        }
    }

    private void reload(@Nonnull PluginState state) {
        this.messageContainer.clear();
        this.messageContainer.load(state.messages());
        this.configurationManager.reload(this);
        this.diseaseManager.reload(this);
        this.executorUtil.runAsync(this::updateDatabaseModel);
        this.playerManager.reload(this);
        this.commandManager.reload(this);
        this.washBasinManager.reload(this);
        this.bloodstreamManager.reload(this);
        this.placeholderManager.reload(this);
        this.essentialsManager.reload(this);
        this.reloadTask = null;
        getLogger().info("Reload complete!");
    }

    @Nonnull
    public synchronized CompletableFuture<Void> reload() {
        if (this.reloadTask != null && !this.reloadTask.isDone()) {
            return this.reloadTask;
        }
        getLogger().info("Reloading Health");
        CompletableFuture<PluginState> futureSettings = this.executorUtil.runAsync(this::loadState);
        this.reloadTask = futureSettings.thenAccept(instance -> this.executorUtil.runSync(() -> reload(instance)));
        return this.reloadTask;
    }

    private PluginState loadState() throws IOException {
        return new PluginState(loadMessageDefinitions());
    }

    @Nonnull
    private MessageContainer loadMessages() throws IOException {
        MessageContainer container = new MessageContainer();
        container.load(loadMessageDefinitions());
        return container;
    }

    /** Loads the data folder's {@code messages.yml} over the bundled copy, which supplies absent keys. */
    @Nonnull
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
            Files.createDirectory(dataFolder.toPath());
        }
    }

    /**
     * Ensures {@code resourceName.yml} exists in the data folder (copy from jar) and returns its path.
     */
    @Nonnull
    private Path resourceYamlPath(@Nonnull String resourceName) throws IOException {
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
    @Nonnull
    private String databaseJdbcUrl() {
        return "jdbc:sqlite:" + new File(getDataFolder(), "database.db").getAbsolutePath();
    }
}

