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
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.ItemTreatment;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.listener.ConsumeListener;
import tr.zeltuv.democracy.listener.DamageListener;
import tr.zeltuv.democracy.listener.HoldListener;
import tr.zeltuv.democracy.listener.InteractListener;
import tr.zeltuv.democracy.listener.TickListener;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.SimpleRegistry;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiseaseManager implements IManager {

    private final UserManager userManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Disease> diseaseRegistry;
    private final GameModelRegistry<Symptom> symptomRegistry;

    private Map<String, Disease> allDisease = null;
    private Map<String, Disease> contagiousDiseases = null;
    private Map<String, List<String>> disabledRegions = new HashMap<>();
    private Map<String, ItemTreatment> treatements = new HashMap<>();
    private List<String> disabledWorlds = new ArrayList<>();
    private Vector contagiousArea = null;

    public DiseaseManager(@Nonnull UserManager userManager) {
        this.userManager = userManager;
        this.treatmentRegistry = new SimpleRegistry<>("democracyhealth:treatments");
        this.diseaseRegistry = new SimpleRegistry<>("democracyhealth:diseases");
        this.symptomRegistry = new SimpleRegistry<>("democracyhealth:symptoms");

    }

    @Override
    public void load(DiseasePlugin plugin) {
        this.loadContagiousArea();
        this.loadDisableWorlds();
        this.loadDisableRegions();
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new ConsumeListener(this.userManager), plugin);
        pluginManager.registerEvents(new DamageListener(this.userManager), plugin);
        pluginManager.registerEvents(new HoldListener(this.treatmentRegistry), plugin);
        pluginManager.registerEvents(new InteractListener(this.userManager, this), plugin);
        pluginManager.registerEvents(new TickListener(userManager, this), plugin);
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
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));
        for (ProtectedRegion region : set.getRegions()) {
            if (!this.disabledRegions.containsKey(world.getName()) || !this.disabledRegions.get(world.getName()).contains(region.getId())) continue;
            return true;
        }
        return false;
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
        return this.disabledWorlds;
    }

    public Vector getContagiousArea() {
        return this.contagiousArea;
    }

    @Deprecated
    public Map<String, Disease> getAllDiseases() {
        if (this.allDisease == null) {
            this.allDisease = new HashMap<>();
        }
        return this.allDisease;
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
}

