package com.minecraftcitiesnetwork.health;

import java.nio.file.Path;
import com.minecraftcitiesnetwork.health.disease.TreatmentService;
import com.minecraftcitiesnetwork.health.disease.DisabledRegions;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.configuration.BundledFiles;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.PluginRootConfig;
import com.minecraftcitiesnetwork.health.database.BlockDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.Database;
import com.minecraftcitiesnetwork.health.database.PlayerDatabaseAdapter;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteDatabase;
import com.minecraftcitiesnetwork.health.database.sqlite.SqliteSchemaMigrator;
import com.minecraftcitiesnetwork.health.disease.GameModelLoader;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.essentials.AfkChecker;
import com.minecraftcitiesnetwork.health.listener.ConsumeListener;
import com.minecraftcitiesnetwork.health.listener.DamageListener;
import com.minecraftcitiesnetwork.health.listener.HoldListener;
import com.minecraftcitiesnetwork.health.listener.InteractListener;
import com.minecraftcitiesnetwork.health.listener.PlayerListener;
import com.minecraftcitiesnetwork.health.listener.WashBasinListener;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.localization.MessagesYamlLoader;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.manager.impl.BloodstreamManager;
import com.minecraftcitiesnetwork.health.manager.impl.CommandManager;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlaceholderManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.temperature.TemperatureModifiers;
import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.logging.Level;

public class DiseasePlugin extends JavaPlugin {

    private static final Duration SHUTDOWN_TIMEOUT = Duration.ofSeconds(30);

    private final MessageContainer messageContainer = new MessageContainer();
    private BundledFiles bundledFiles;
    private PluginConfiguration pluginConfiguration;
    private GameModelLoader modelLoader;
    private Database database;
    private DatabaseExecutor databaseExecutor;
    private PlayerDatabaseAdapter playerDatabaseAdapter;
    private DiseaseManager diseaseManager;
    private PlayerManager playerManager;
    private WashBasinController washBasinController;
    private List<IManager> managers = List.of();
    private ReloadPipeline<PluginState> reloadPipeline;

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
        this.bundledFiles = new BundledFiles(getDataFolder().toPath(), getLogger());
        this.bundledFiles.writeReference("examples.yml");
        this.pluginConfiguration = new PluginConfiguration(this.bundledFiles);
        this.modelLoader = new GameModelLoader(getDataFolder().toPath(), getLogger());
        // A model file that does not load is only logged here: the rest of the plugin still works without it.
        PluginState state = loadState();
        openDatabase();
        syncStoredModels(state.models());
        Executor mainThreadExecutor = getServer().getScheduler().getMainThreadExecutor(this);
        this.databaseExecutor = new DatabaseExecutor(mainThreadExecutor, getLogger());

        this.diseaseManager = new DiseaseManager();
        DisabledRegions disabledRegions = new DisabledRegions(this.pluginConfiguration);
        this.playerManager = new PlayerManager(this, this.databaseExecutor, this.playerDatabaseAdapter,
                this.pluginConfiguration, this.diseaseManager, disabledRegions,
                AfkChecker.find(this));
        this.washBasinController = new WashBasinController(this.databaseExecutor,
                new BlockDatabaseAdapter(this.database));
        use(state);

        registerListeners(disabledRegions);
        this.managers = List.of(
                this.playerManager,
                new BloodstreamManager(this.playerManager, this.diseaseManager.treatmentRegistry(),
                        this.pluginConfiguration),
                new PlaceholderManager(this.playerManager, this.messageContainer, this.pluginConfiguration));
        this.managers.forEach(manager -> manager.load(this));
        this.reloadPipeline = new ReloadPipeline<>(this::loadCompleteState, this::applyReloadedState,
                this.databaseExecutor);
        CommandManager.register(this, mainThreadExecutor, this.pluginConfiguration, this.playerManager,
                this.diseaseManager, this.washBasinController, this.messageContainer);
    }

    private void openDatabase() throws IOException, SQLException {
        Path file = getDataFolder().toPath().resolve("database.db").toAbsolutePath();
        if (SqliteSchemaMigrator.migrate(file, getLogger())) {
            getLogger().warning("Upgraded from Health 4.x. Permissions were renamed too, and the old names no "
                    + "longer work: see docs/upgrading-to-5.0.md in the Health repository.");
        }
        this.database = new SqliteDatabase(file);
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.database, getLogger());
    }

    private void syncStoredModels(@NotNull LoadedModels models) {
        try {
            this.playerDatabaseAdapter.syncModels(models);
        } catch (RuntimeException ex) {
            getLogger().log(Level.SEVERE, "Failed to update database to latest game model data!", ex);
        }
    }

    private void registerListeners(@NotNull DisabledRegions disabledRegions) {
        TreatmentService treatmentService = new TreatmentService(this.diseaseManager, this.pluginConfiguration,
                this.messageContainer, getServer());
        List<Listener> listeners = List.of(
                new PlayerListener(this.playerManager),
                new ConsumeListener(this.playerManager),
                new DamageListener(this.playerManager),
                new HoldListener(this.diseaseManager, this.messageContainer),
                new InteractListener(this.playerManager, this.diseaseManager, treatmentService, disabledRegions,
                        this.messageContainer),
                new WashBasinListener(this.washBasinController, this.playerManager, this.pluginConfiguration,
                        this.messageContainer));
        listeners.forEach(listener -> getServer().getPluginManager().registerEvents(listener, this));
    }

    @Override
    public void onDisable() {
        // Queued saves are older than what the managers are about to write, so they have to land first.
        if (this.databaseExecutor != null) {
            this.databaseExecutor.close(SHUTDOWN_TIMEOUT);
        }
        for (IManager manager : this.managers) {
            try {
                manager.unload();
            } catch (RuntimeException ex) {
                getLogger().log(Level.SEVERE, "Failed to unload " + manager.getClass().getSimpleName(), ex);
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

    /** Reads every file without putting any of it into effect. */
    @NotNull
    private PluginState loadState() throws IOException {
        PluginRootConfig configuration = this.pluginConfiguration.read();
        LoadedModels models = this.modelLoader.load();
        String generalInfection = configuration.disease().generalInfectionDiseaseId();
        if (generalInfection != null && !generalInfection.isBlank()
                && models.diseases().models().stream().noneMatch(disease -> disease.id().equals(generalInfection))) {
            getLogger().warning("general-infection-disease-id in configuration.yml names an unknown disease '"
                    + generalInfection + "'");
        }
        return new PluginState(
                MessagesYamlLoader.load(this.bundledFiles.read("messages.yml", Set.of(),
                        TypeSerializerCollection.defaults())),
                configuration,
                TemperatureModifiers.create(configuration.temperature(), getLogger()),
                models);
    }

    @NotNull
    private PluginState loadCompleteState() throws IOException {
        PluginState state = loadState();
        if (!state.models().complete()) {
            throw new IOException("Some disease, symptom, treatment or vaccine files did not load; "
                    + "see the warnings above");
        }
        return state;
    }

    /** Puts what {@link #loadState} read into effect, at startup and on reload. */
    private void use(@NotNull PluginState state) {
        this.messageContainer.load(state.messages());
        this.pluginConfiguration.apply(state.configuration());
        this.diseaseManager.apply(state.models());
        this.playerManager.setTemperatureModifiers(state.temperatureModifiers());
        this.washBasinController.reload();
    }

    private void applyReloadedState(@NotNull PluginState state) {
        use(state);
        this.databaseExecutor.execute(() -> syncStoredModels(state.models()));
        this.managers.forEach(manager -> manager.reload(this));
        getLogger().info("Reload complete!");
    }
}
