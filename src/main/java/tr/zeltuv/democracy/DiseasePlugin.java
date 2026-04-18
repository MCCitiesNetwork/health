package tr.zeltuv.democracy;

import org.bukkit.plugin.java.JavaPlugin;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.database.BlockDatabaseAdapter;
import tr.zeltuv.democracy.database.PlayerDatabaseAdapter;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.disease.VaccineModelData;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.disease.model.ItemTreatmentModelData;
import tr.zeltuv.democracy.disease.model.SymptomModelData;
import tr.zeltuv.democracy.listener.PlayerListener;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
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
import tr.zeltuv.democracy.utils.model.Serializers;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DiseasePlugin extends JavaPlugin {

    private final ExecutorUtil executorUtil = new ExecutorUtil(this);

    private BlockDatabaseAdapter blockDatabaseAdapter;
    private PlayerDatabaseAdapter playerDatabaseAdapter;
    private PlayerManager playerManager;

    private ConfigurationManager configurationManager;
    private CommandManager commandManager;
    private DiseaseManager diseaseManager;
    private PlaceholderManager placeholderManager;
    private WashBasinManager washBasinManager;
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
        this.blockDatabaseAdapter = new BlockDatabaseAdapter();
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter();
        try {
            String jdbcUrl = databaseJdbcUrl();
            this.blockDatabaseAdapter.init(jdbcUrl);
            this.playerDatabaseAdapter.init(jdbcUrl);
        } catch (SQLException ex) {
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
                this.washBasinManager);
    }

    private void updateDatabaseModel() {
        Collection<Disease> diseases = this.diseaseManager.diseaseRegistry().values();
        Collection<Symptom> symptoms = this.diseaseManager.symptomRegistry().values();
        Collection<Vaccine> vaccines = this.diseaseManager.vaccineRegistry().values();
        try {
            this.playerDatabaseAdapter.updateDiseases(diseases);
            this.playerDatabaseAdapter.updateSymptoms(symptoms);
            this.playerDatabaseAdapter.updateVaccines(vaccines);
        } catch (SQLException ex) {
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
        this.blockDatabaseAdapter.close();
        this.playerDatabaseAdapter.close();
    }

    private void reload(@Nonnull PluginState state) {
        this.messageContainer.clear();
        try {
            this.messageContainer.load(state.messagesRoot());
        } catch (ConfigurateException ex) {
            getLogger().severe("Failed to reload messages!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        try {
            String jdbcUrl = databaseJdbcUrl();
            this.blockDatabaseAdapter.reload(jdbcUrl);
            this.playerDatabaseAdapter.reload(jdbcUrl);
        } catch (SQLException ex) {
            getLogger().severe("Failed to reload database connections");
            ex.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.configurationManager.reload(this);
        this.diseaseManager.reload(this);
        this.executorUtil.runAsync(this::updateDatabaseModel);
        this.playerManager.reload(this);
        this.commandManager.reload(this);
        this.washBasinManager.reload(this);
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
        ConfigurationNode messageRoot = copyDefaultsYaml("messages");
        return new PluginState(messageRoot);
    }


    @Nonnull
    private MessageContainer loadMessages() throws IOException {
        MessageContainer container = new MessageContainer();
        ConfigurationNode existing = copyDefaultsYaml("messages");
        container.load(existing);
        return container;
    }

    private void loadDummyData() {
        File file = new File(getDataFolder(), "dummy-input.yml");
        try {
            var loader = YamlConfigurationLoader.builder().file(file)
                    .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                    .indent(2)
                    .nodeStyle(NodeStyle.BLOCK)
                    .build();
            ConfigurationNode node = loader.load();
            DiseaseModelData exampleDisease = node.node("example-disease").get(DiseaseModelData.class);
            ItemTreatmentModelData exampleTreatment = node.node("example-treatment").get(ItemTreatmentModelData.class);
            SymptomModelData exampleSymptom = node.node("example-symptom").get(SymptomModelData.class);
            VaccineModelData exampleVaccine = node.node("example-vaccine").get(VaccineModelData.class);
        } catch (IOException ex) {
            getLogger().warning("Failed to load dummy data");
            ex.printStackTrace();
        }
    }

    private void saveDummyData() {
        DiseaseModelData diseaseModelData = DummyData.generateDiseaseData();
        ItemTreatmentModelData itemTreatmentModelData = DummyData.generateItemTreatmentData();
        SymptomModelData symptomModelData = DummyData.generateSymptomData();
        VaccineModelData vaccineModelData = DummyData.generateVaccineData();
        File file = new File(getDataFolder(), "dummy-data.yml");
        try {
            var loader = YamlConfigurationLoader.builder().file(file)
                    .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                    .indent(2)
                    .nodeStyle(NodeStyle.BLOCK)
                    .build();

            ConfigurationNode node = loader.createNode();
            node.node("dummy-disease").set(diseaseModelData);
            node.node("dummy-symptom").set(symptomModelData);
            node.node("dummy-item-treatment").set(itemTreatmentModelData);
            node.node("dummy-vaccine").set(vaccineModelData);
            loader.save(node);
        } catch (IOException ex) {
            getLogger().warning("Failed to write dummy data!");
            ex.printStackTrace();
        }
    }

    private void initDataFolder() throws IOException {
        File dataFolder = getDataFolder();
        if (!dataFolder.isDirectory()) {
            Files.createDirectory(dataFolder.toPath());
        }
    }

    private ConfigurationNode copyDefaultsYaml(@Nonnull String resourceName) throws IOException {
        String fileName = resourceName + ".yml";
        File file = new File(getDataFolder(), fileName);
        if (!file.exists()) {
           try (FileOutputStream fileOutputStream = new FileOutputStream(file);
                InputStream inputStream = getResource(fileName)) {
               if (inputStream == null) {
                   getLogger().severe("Failed to copy default messages!");
               } else {
                   inputStream.transferTo(fileOutputStream);
               }
           }
        }
        YamlConfigurationLoader existingLoader = yamlLoader()
                .file(file)
                .build();
        return existingLoader.load();
    }

    private YamlConfigurationLoader.Builder yamlLoader() {
        return YamlConfigurationLoader.builder()
                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                .nodeStyle(NodeStyle.BLOCK);
    }

    /**
     * SQLite file in the plugin data folder ({@code database.db}).
     */
    @Nonnull
    private String databaseJdbcUrl() {
        return "jdbc:sqlite:" + new File(getDataFolder(), "database.db").getAbsolutePath();
    }
}

