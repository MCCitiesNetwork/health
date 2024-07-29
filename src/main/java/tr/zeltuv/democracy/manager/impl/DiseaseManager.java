/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldedit.bukkit.BukkitAdapter
 *  com.sk89q.worldguard.WorldGuard
 *  com.sk89q.worldguard.protection.ApplicableRegionSet
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 *  com.sk89q.worldguard.protection.regions.RegionContainer
 *  com.sk89q.worldguard.protection.regions.RegionQuery
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Biome
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.EntityType
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.util.Vector
 */
package tr.zeltuv.democracy.manager.impl;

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
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.Settings;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.ItemTreatment;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.TreatmentUtil;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.disease.VaccineModelData;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.disease.model.ItemTreatmentModelData;
import tr.zeltuv.democracy.disease.model.SymptomModelData;
import tr.zeltuv.democracy.listener.ConsumeListener;
import tr.zeltuv.democracy.listener.DamageListener;
import tr.zeltuv.democracy.listener.HoldListener;
import tr.zeltuv.democracy.listener.InteractListener;
import tr.zeltuv.democracy.listener.TickListener;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.utils.model.Serializers;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;
import tr.zeltuv.democracy.utils.registry.SimpleRegistry;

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

    private final Map<String, List<String>> disabledRegions = new HashMap<>();
    private final List<String> disabledWorlds = new ArrayList<>();
    private Vector contagiousArea = null;

    private final Path dataFolder;

    public DiseaseManager(
            @Nonnull Logger logger,
            @Nonnull File dataFolder,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer,
            @Nonnull Settings settings
    ) {
        this.dataFolder = dataFolder.toPath();
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.treatmentRegistry = new SimpleRegistry<>("democracyhealth:treatments");
        this.diseaseRegistry = new SimpleRegistry<>("democracyhealth:diseases");
        this.symptomRegistry = new SimpleRegistry<>("democracyhealth:symptoms");
        this.vaccineRegistry = new SimpleRegistry<>("democracyhealth:vaccines");
        this.treatmentUtil = new TreatmentUtil(this.symptomRegistry,
                this.diseaseRegistry,
                this.messageContainer,
                logger,
                settings.generalInfectionDiseaseId(),
                settings.washBasinEffectiveDuration()
        );

    }

    @Override
    public void load(Plugin plugin, Settings settings) {
        try {
            loadData(plugin.getLogger());
        } catch (IOException ex) {
            plugin.getLogger().severe("Disease manager failed to load data!");
            ex.printStackTrace();
        }
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new ConsumeListener(this.playerManager), plugin);
        pluginManager.registerEvents(new DamageListener(this.playerManager), plugin);
        pluginManager.registerEvents(new HoldListener(this.treatmentRegistry, this.messageContainer), plugin);
        pluginManager.registerEvents(new InteractListener(this.playerManager, this.treatmentRegistry, this.treatmentUtil), plugin);
        pluginManager.registerEvents(new TickListener(this.playerManager, this.diseaseRegistry), plugin);
    }

    @Override
    public void unload() {
    }

    @Override
    public void reload(@NotNull Plugin plugin, Settings settings) {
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

    public void loadDisableRegions() {
        for (String key : Configuration.CONFIGURATION.getFileConfiguration().getConfigurationSection("disabled-regions").getKeys(false)) {
            this.disabledRegions.put(key, Configuration.CONFIGURATION.getFileConfiguration().getStringList("disabled-regions." + key));
        }
        this.disabledWorlds.addAll(Configuration.CONFIGURATION.getStringList("disabled-worlds", false));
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

    public void loadDisableWorlds() {
        this.disabledWorlds.addAll(Configuration.CONFIGURATION.getStringList("disabled-worlds", false));
    }

    private void loadContagiousArea() {
        double x = Configuration.CONFIGURATION.getDouble("contagious-distance-x");
        double y = Configuration.CONFIGURATION.getDouble("contagious-distance-y");
        double z = Configuration.CONFIGURATION.getDouble("contagious-distance-z");
        this.contagiousArea = new Vector(x, y, z);
    }

    public List<String> getDisabledWorlds() {
        return Collections.unmodifiableList(this.disabledWorlds);
    }

    public Vector getContagiousArea() {
        return this.contagiousArea;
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
        loadModelData(logger, "vaccines", "vaccine", VaccineModelData.class, this::createVaccine, this.vaccineRegistry);
        // Load legacy
        this.loadContagiousArea();
        this.loadDisableWorlds();
        this.loadDisableRegions();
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
                        var loader = YamlConfigurationLoader.builder()
                                .source(() -> Files.newBufferedReader(path))
                                .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                                .build();
                        try {
                            ConfigurationNode root = loader.load();
                            D modelData = root.get(dataClass);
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
}

