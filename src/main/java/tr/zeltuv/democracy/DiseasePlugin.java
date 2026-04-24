package tr.zeltuv.democracy;

import org.bukkit.plugin.java.JavaPlugin;
import tr.zeltuv.democracy.configuration.DevDummyDataYaml;
import tr.zeltuv.democracy.database.BlockDatabaseAdapter;
import tr.zeltuv.democracy.database.Database;
import tr.zeltuv.democracy.database.PlayerDatabaseAdapter;
import tr.zeltuv.democracy.database.sqlite.SqliteDatabase;
import tr.zeltuv.democracy.database.sqlite.SqliteSchemaMigrator;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.listener.PlayerListener;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.localization.MessagesYamlLoader;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.manager.impl.BloodstreamManager;
import tr.zeltuv.democracy.manager.impl.CommandManager;
import tr.zeltuv.democracy.manager.impl.ConfigurationManager;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlaceholderManager;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.manager.impl.WashBasinManager;
import tr.zeltuv.democracy.player.PlayerFactory;
import tr.zeltuv.democracy.player.SimplePlayerFactory;
import tr.zeltuv.democracy.temperature.TemperatureModifiers;
import tr.zeltuv.democracy.utils.ExecutorUtil;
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
            this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.database);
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

        this.playerManager = new PlayerManager(this, this.executorUtil, this.playerDatabaseAdapter,
                this.pluginConfiguration, temperatureModifiers);
        this.playerManager.load(this);

        this.diseaseManager = new DiseaseManager(getLogger(), getDataFolder(), this.playerManager, this.messageContainer,
                this.pluginConfiguration);
        this.diseaseManager.load(this);

        this.washBasinManager = new WashBasinManager(this.blockDatabaseAdapter, this.playerManager);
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
        this.reloadTask = null;
        getLogger().info("Reload complete!");
    }

    @Nonnull
    public synchronized CompletableFuture<Void> reload() {
        if (this.reloadTask != null && !this.reloadTask.isDone()) {
            return this.reloadTask;
        }
        getLogger().info("Reloading DemocracyHealth");
        CompletableFuture<PluginState> futureSettings = this.executorUtil.runAsync(this::loadState);
        this.reloadTask = futureSettings.thenAccept(instance -> this.executorUtil.runSync(() -> reload(instance)));
        return this.reloadTask;
    }

    private PluginState loadState() throws IOException {
        return new PluginState(MessagesYamlLoader.load(resourceYamlPath("messages")));
    }

    @Nonnull
    private MessageContainer loadMessages() throws IOException {
        MessageContainer container = new MessageContainer();
        container.load(MessagesYamlLoader.load(resourceYamlPath("messages")));
        return container;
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

