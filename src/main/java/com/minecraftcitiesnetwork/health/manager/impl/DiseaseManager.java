package com.minecraftcitiesnetwork.health.manager.impl;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.Scope;
import com.minecraftcitiesnetwork.health.configuration.YamlMappingLoader;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.SurgeryTreatment;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryModelData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.listener.ConsumeListener;
import com.minecraftcitiesnetwork.health.listener.DamageListener;
import com.minecraftcitiesnetwork.health.listener.HoldListener;
import com.minecraftcitiesnetwork.health.listener.InteractListener;
import com.minecraftcitiesnetwork.health.listener.SurgeryMoveListener;
import com.minecraftcitiesnetwork.health.listener.SurgeryQuitListener;
import com.minecraftcitiesnetwork.health.surgery.SurgeryService;
import com.minecraftcitiesnetwork.health.surgery.SurgerySessionManager;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.utils.model.Serializers;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.registry.SimpleRegistry;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class DiseaseManager implements IManager {

    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Disease> diseaseRegistry;
    private final GameModelRegistry<Symptom> symptomRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;
    private final TreatmentUtil treatmentUtil;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;
    private final SurgerySessionManager surgerySessionManager;
    private final Logger logger;
    private SurgeryService surgeryService;

    private final Map<String, List<String>> disabledRegions = new HashMap<>();
    private final List<String> disabledWorlds = new ArrayList<>();

    private final Path dataFolder;

    public DiseaseManager(
            @Nonnull Logger logger,
            @Nonnull File dataFolder,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer,
            @Nonnull PluginConfiguration pluginConfiguration
    ) {
        this.dataFolder = dataFolder.toPath();
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.pluginConfiguration = pluginConfiguration;
        this.logger = logger;
        this.treatmentRegistry = new SimpleRegistry<>("health:treatments");
        this.diseaseRegistry = new SimpleRegistry<>("health:diseases");
        this.symptomRegistry = new SimpleRegistry<>("health:symptoms");
        this.vaccineRegistry = new SimpleRegistry<>("health:vaccines");
        this.treatmentUtil = new TreatmentUtil(this.symptomRegistry, this.diseaseRegistry, logger, pluginConfiguration);
        this.surgerySessionManager = new SurgerySessionManager();
    }

    @Override
    public void load(Plugin plugin) {
        this.surgeryService = new SurgeryService(
                plugin,
                this.playerManager,
                this.surgerySessionManager,
                this.treatmentUtil,
                this.treatmentRegistry,
                this.messageContainer,
                plugin.getLogger());
        try {
            loadData(plugin.getLogger());
        } catch (IOException ex) {
            plugin.getLogger().severe("Disease manager failed to load data!");
            ex.printStackTrace();
        }
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new ConsumeListener(this.playerManager), plugin);
        pluginManager.registerEvents(new DamageListener(this.playerManager, this.surgeryService), plugin);
        pluginManager.registerEvents(new HoldListener(this.treatmentRegistry, this.vaccineRegistry, this.messageContainer, this.surgeryService), plugin);
        pluginManager.registerEvents(new InteractListener(
                this.playerManager,
                this.treatmentRegistry,
                this.vaccineRegistry,
                this,
                this.messageContainer,
                this.surgeryService
        ), plugin);
        pluginManager.registerEvents(new SurgeryMoveListener(this.playerManager, this.surgeryService), plugin);
        pluginManager.registerEvents(new SurgeryQuitListener(this.surgeryService), plugin);
    }

    @Override
    public void unload() {
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        this.treatmentUtil.reloadFromConfiguration();
        clearData();
        try {
            loadData(plugin.getLogger());
        } catch (IOException ex) {
            plugin.getLogger().severe("Disease manager failed to load data!");
            ex.printStackTrace();
        }
    }

    private void clearData() {
        this.diseaseRegistry.clear();
        this.symptomRegistry.clear();
        this.vaccineRegistry.clear();
        this.treatmentRegistry.clear();
        this.disabledRegions.clear();
        this.disabledWorlds.clear();
    }

    public void loadScopeFromConfiguration() {
        Scope scope = this.pluginConfiguration.root().scope();
        this.disabledRegions.clear();
        this.disabledWorlds.clear();
        this.disabledRegions.putAll(scope.disabledRegions());
        this.disabledWorlds.addAll(scope.disabledWorlds());
    }

    public boolean isDisabledRegion(Location location) {
        World world = location.getWorld();
        if (isDisabledWorld(world)) {
            return true;
        }
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));
        for (ProtectedRegion region : set.getRegions()) {
            if (!this.disabledRegions.containsKey(world.getName()) || !this.disabledRegions.get(world.getName()).contains(region.getId())) continue;
            return true;
        }
        return false;
    }

    public boolean isDisabledWorld(@Nonnull World world) {
        return this.disabledWorlds.contains(world.getName());
    }

    public boolean isTreatmentDisabledForOthers(@Nonnull ItemTreatment treatment, @Nonnull Location location) {
        Map<String, List<String>> regionConfig = treatment.data().disabledAdministerableToOthersRegions();
        if (regionConfig.isEmpty()) {
            return false;
        }
        World world = location.getWorld();
        List<String> worldRegions = regionConfig.get(world.getName());
        if (worldRegions == null || worldRegions.isEmpty()) {
            return false;
        }
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));
        for (ProtectedRegion region : set.getRegions()) {
            if (worldRegions.contains(region.getId())) {
                return true;
            }
        }
        return false;
    }

    public List<String> getDisabledWorlds() {
        return Collections.unmodifiableList(this.disabledWorlds);
    }

    private void loadData(@Nonnull Logger logger) throws IOException {
        loadModelData(logger, "symptoms", "symptoms", SymptomModelData.class, Symptom::new, this.symptomRegistry);
        loadModelData(logger, "diseases", "disease", DiseaseModelData.class, this::createDisease, this.diseaseRegistry);
        loadModelData(logger,
                "treatments",
                "treatment",
                ItemTreatmentModelData.class,
                this::createItemTreatment,
                this.treatmentRegistry);
        loadModelData(logger,
                "surgeries",
                "surgery",
                SurgeryModelData.class,
                this::createSurgery,
                this.treatmentRegistry);
        loadModelData(logger, "vaccines", "vaccine", VaccineModelData.class, this::createVaccine, this.vaccineRegistry);
        this.loadScopeFromConfiguration();
    }

    @Nonnull
    private Vaccine createVaccine(@Nonnull VaccineModelData data) {
        return new Vaccine(this.diseaseRegistry, data);
    }

    @Nonnull
    private ItemTreatment createItemTreatment(@Nonnull ItemTreatmentModelData data) {
        return new ItemTreatment(this.diseaseRegistry, data);
    }

    @Nonnull
    private SurgeryTreatment createSurgery(@Nonnull SurgeryModelData data) {
        if (Boolean.TRUE.equals(data.selfAdministerableRaw())) {
            this.logger.warning(() -> "Surgery '" + data.id()
                    + "' has self-administerable=true; ignoring self-administerable field (surgery is always other-only).");
        }
        return new SurgeryTreatment(this.diseaseRegistry, data);
    }

    @Nonnull
    private Disease createDisease(@Nonnull DiseaseModelData diseaseModelData) {
        return new Disease(this.symptomRegistry, diseaseModelData);
    }

    /**
     * Load model data
     *
     * @param logger       The logger to use
     * @param dataPath     The data path
     * @param name         The name of game model
     * @param dataClass    The data class
     * @param modelFactory The factory to use
     * @param registry     The registry to register the game model to
     * @param <T>          The game model type
     * @param <D>          The dataclass type
     * @throws IOException Thrown if an error occurred when trying to deserialize the data.
     */
    private <T extends Identifiable, D> void loadModelData(
            @Nonnull Logger logger,
            @Nonnull String dataPath,
            @Nonnull String name,
            @Nonnull Class<D> dataClass,
            @Nonnull Function<D, T> modelFactory,
            @Nonnull GameModelRegistry<T> registry
    ) throws IOException {
        Path dirPath = this.dataFolder.resolve(dataPath);
        if (!Files.isDirectory(dirPath)) {
            Files.createDirectory(dirPath);
            logger.warning(() -> "No data found for model: " + name);
            return;
        }
        try (Stream<Path> stream = Files.walk(dirPath, 1)) {
            stream.filter(Files::isRegularFile)
                    .map(path -> {
                        try {
                            D modelData = YamlMappingLoader.loadModelData(path, dataClass, Serializers.createDefaults());
                            return modelFactory.apply(modelData);
                        } catch (IOException ex) {
                            logger.warning(() -> "Failed to load " + name + " data at " + path.getFileName());
                            ex.printStackTrace();
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .forEach(model -> {
                        try {
                            registry.register(model);
                        } catch (Exception ex) {
                            logger.warning(() -> "Failed to register " + name + " with id: " + model.id());
                        }
                    });
        }
    }

    @Nonnull
    public GameModelRegistry<Treatment> treatmentRegistry() {
        return this.treatmentRegistry;
    }

    @Nonnull
    public GameModelRegistry<Disease> diseaseRegistry() {
        return this.diseaseRegistry;
    }

    @Nonnull
    public GameModelRegistry<Symptom> symptomRegistry() {
        return this.symptomRegistry;
    }

    @Nonnull
    public GameModelRegistry<Vaccine> vaccineRegistry() {
        return this.vaccineRegistry;
    }

    @Nonnull
    public TreatmentUtil treatmentUtil() {
        return this.treatmentUtil;
    }

    @Nonnull
    public SurgerySessionManager surgerySessionManager() {
        return this.surgerySessionManager;
    }

    @Nonnull
    public SurgeryService surgeryService() {
        return this.surgeryService;
    }
}

