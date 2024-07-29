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
import org.bukkit.plugin.PluginManager;
import org.bukkit.util.Vector;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.DiseasePlugin;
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
    public void load(DiseasePlugin plugin) {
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
        pluginManager.registerEvents(new TickListener(playerManager, this.diseaseRegistry), plugin);
    }

    @Override
    public void unload() {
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
        loadSymptoms(logger);
        loadDiseases(logger);
        loadTreatments(logger);
        loadVaccines(logger);

        // Load legacy
        this.loadContagiousArea();
        this.loadDisableWorlds();
        this.loadDisableRegions();
    }

    private void loadVaccines(@Nonnull Logger logger) throws IOException {
        Path dirPath = this.dataFolder.resolve("vaccines");
        if (!Files.isDirectory(dirPath)) {
            Files.createDirectory(dirPath);
            logger.warning("No vaccines found!");
            return;
        }
        try (Stream<Path> stream = Files.walk(dirPath, 1)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                var loader = YamlConfigurationLoader.builder()
                        .source(() -> Files.newBufferedReader(path))
                        .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                        .build();
                try {
                    ConfigurationNode root = loader.load();
                    VaccineModelData vaccineModelData = root.get(VaccineModelData.class);
                    if (vaccineModelData == null) {
                        logger.warning("Vaccine data is null: " + path.getFileName());
                        return;
                    }
                    Vaccine vaccine = new Vaccine(this.diseaseRegistry, vaccineModelData);
                    this.vaccineRegistry.register(vaccine);
                } catch (IOException ex) {
                    logger.warning("Failed to load vaccine: " + path.getFileName());
                    ex.printStackTrace();
                }
            });
        }
    }


    private void loadTreatments(@Nonnull Logger logger) throws IOException {
        Path dirPath = this.dataFolder.resolve("treatments");
        if (!Files.isDirectory(dirPath)) {
            Files.createDirectory(dirPath);
            logger.warning("No treatments found!");
            return;
        }
        try (Stream<Path> stream = Files.walk(dirPath, 1)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                var loader = YamlConfigurationLoader.builder()
                        .source(() -> Files.newBufferedReader(path))
                        .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                        .build();
                try {
                    ConfigurationNode root = loader.load();
                    ItemTreatmentModelData itemTreatmentModelData = root.get(ItemTreatmentModelData.class);
                    if (itemTreatmentModelData == null) {
                        logger.warning("Item treatment data is null: " + path.getFileName());
                        return;
                    }
                    ItemTreatment itemTreatment = new ItemTreatment(this.diseaseRegistry, itemTreatmentModelData);
                    this.treatmentRegistry.register(itemTreatment);
                } catch (IOException ex) {
                    logger.warning("Failed to load treatment: " + path.getFileName());
                    ex.printStackTrace();
                }
            });
        }
    }

    private void loadSymptoms(@Nonnull Logger logger) throws IOException {
        Path dirPath = this.dataFolder.resolve("symptoms");
        if (!Files.isDirectory(dirPath)) {
            Files.createDirectory(dirPath);
            logger.warning("No symptoms found!");
            return;
        }
        try (Stream<Path> stream = Files.walk(dirPath, 1)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                var loader = YamlConfigurationLoader.builder()
                        .source(() -> Files.newBufferedReader(path))
                        .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                        .build();
                try {
                    ConfigurationNode root = loader.load();
                    SymptomModelData symptomModelData = root.get(SymptomModelData.class);
                    if (symptomModelData == null) {
                        logger.warning("Symptom data is null: " + path.getFileName());
                        return;
                    }
                    Symptom symptom = new Symptom(symptomModelData);
                    this.symptomRegistry.register(symptom);
                } catch (IOException ex) {
                    logger.warning("Failed to load symptom: " + path.getFileName());
                    ex.printStackTrace();
                }
            });
        }
    }

    private void loadDiseases(@Nonnull Logger logger) throws IOException {
        Path dirPath = this.dataFolder.resolve("diseases");
        if (!Files.isDirectory(dirPath)) {
            Files.createDirectory(dirPath);
            logger.warning("No diseases found!");
            return;
        }
        try (Stream<Path> stream = Files.walk(dirPath, 1)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                var loader = YamlConfigurationLoader.builder()
                        .source(() -> Files.newBufferedReader(path))
                        .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                        .build();
                try {
                    ConfigurationNode root = loader.load();
                    DiseaseModelData diseaseModelData = root.get(DiseaseModelData.class);
                    if (diseaseModelData == null) {
                        logger.warning("Disease data is null: " + path.getFileName());
                        return;
                    }
                    Disease disease = new Disease(this.symptomRegistry, diseaseModelData);
                    this.diseaseRegistry.register(disease);
                } catch (IOException ex) {
                    logger.warning("Failed to load disease: " + path.getFileName());
                    ex.printStackTrace();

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

