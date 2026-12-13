package com.minecraftcitiesnetwork.health.manager.impl;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.Scope;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.GameModelLoader;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.listener.ConsumeListener;
import com.minecraftcitiesnetwork.health.listener.DamageListener;
import com.minecraftcitiesnetwork.health.listener.HoldListener;
import com.minecraftcitiesnetwork.health.listener.InteractListener;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.registry.SimpleRegistry;

import javax.annotation.Nonnull;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DiseaseManager implements IManager {

    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Disease> diseaseRegistry;
    private final GameModelRegistry<Symptom> symptomRegistry;
    private final GameModelRegistry<Vaccine> vaccineRegistry;
    private final TreatmentUtil treatmentUtil;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;

    private final Map<String, List<String>> disabledRegions = new HashMap<>();
    private final List<String> disabledWorlds = new ArrayList<>();

    private final GameModelLoader modelLoader;
    private LoadedModels loadedModels = LoadedModels.none();

    public DiseaseManager(
            @Nonnull Logger logger,
            @Nonnull File dataFolder,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer,
            @Nonnull PluginConfiguration pluginConfiguration,
            @Nonnull Server server
    ) {
        this.modelLoader = new GameModelLoader(dataFolder.toPath(), logger);
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.pluginConfiguration = pluginConfiguration;
        this.treatmentRegistry = new SimpleRegistry<>("health:treatments");
        this.diseaseRegistry = new SimpleRegistry<>("health:diseases");
        this.symptomRegistry = new SimpleRegistry<>("health:symptoms");
        this.vaccineRegistry = new SimpleRegistry<>("health:vaccines");
        this.treatmentUtil = new TreatmentUtil(this.symptomRegistry, this.diseaseRegistry, logger, pluginConfiguration,
                server);
    }

    @Override
    public void load(Plugin plugin) {
        try {
            apply(this.modelLoader.load());
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Could not read the disease data folders", ex);
        }
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new ConsumeListener(this.playerManager), plugin);
        pluginManager.registerEvents(new DamageListener(this.playerManager), plugin);
        pluginManager.registerEvents(new HoldListener(this.treatmentRegistry, this.vaccineRegistry,
                this.messageContainer), plugin);
        pluginManager.registerEvents(new InteractListener(
                this.playerManager,
                this.treatmentRegistry,
                this.vaccineRegistry,
                this,
                this.messageContainer
        ), plugin);
    }

    @Override
    public void unload() {
    }

    @Override
    public void reload(@NotNull Plugin plugin) {
        try {
            apply(this.modelLoader.load());
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Could not read the disease data folders", ex);
        }
    }

    /** Replaces every model in use, and re-reads the settings this manager takes from the configuration. */
    public void apply(@Nonnull LoadedModels models) {
        this.treatmentUtil.reloadFromConfiguration();
        replaceAll(this.symptomRegistry, models.symptoms());
        replaceAll(this.diseaseRegistry, models.diseases());
        replaceAll(this.treatmentRegistry, models.treatments());
        replaceAll(this.vaccineRegistry, models.vaccines());
        this.loadedModels = models;
        loadScopeFromConfiguration();
    }

    private static <T extends Identifiable> void replaceAll(@Nonnull GameModelRegistry<T> registry,
                                                            @Nonnull LoadedModels.Category<T> category) {
        registry.clear();
        category.models().forEach(registry::register);
    }

    /** The models in use, with whether each category loaded completely. */
    @Nonnull
    public LoadedModels loadedModels() {
        return this.loadedModels;
    }

    @Nonnull
    public GameModelLoader modelLoader() {
        return this.modelLoader;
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

