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
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.craft.Cure;
import tr.zeltuv.democracy.listener.ConsumeListener;
import tr.zeltuv.democracy.listener.DamageListener;
import tr.zeltuv.democracy.listener.HoldListener;
import tr.zeltuv.democracy.listener.InteractListener;
import tr.zeltuv.democracy.listener.TickListener;
import tr.zeltuv.democracy.manager.IManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiseaseManager
implements IManager {
    private Map<String, Disease> allDisease = null;
    private Map<String, Disease> contagiousDiseases = null;
    private Map<String, List<String>> disabledRegions = new HashMap<>();
    private Map<String, Cure> cures = new HashMap<>();
    private List<String> disabledWorlds = new ArrayList<>();
    private Vector contagiousArea = null;

    @Override
    public void load(DiseasePlugin plugin) {
        this.loadCures();
        this.loadContagiousArea();
        this.loadDisableWorlds();
        this.loadDisableRegions();
        UserManager userManager = plugin.userManager;
        DiseaseManager diseaseManager = plugin.diseaseManager;
        Bukkit.getPluginManager().registerEvents(new ConsumeListener(plugin), plugin);
        Bukkit.getPluginManager().registerEvents(new DamageListener(plugin), plugin);
        Bukkit.getPluginManager().registerEvents(new HoldListener(), plugin);
        Bukkit.getPluginManager().registerEvents(new InteractListener(plugin, this), plugin);
        Bukkit.getPluginManager().registerEvents(new TickListener(userManager, diseaseManager), plugin);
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

    public void loadCures() {
        FileConfiguration configuration = Configuration.CRAFT.getFileConfiguration();
        for (String key : configuration.getKeys(false)) {
            ConfigurationSection section = configuration.getConfigurationSection(key);
            List<String> curedDiseases = section.getStringList("cured-diseases");
            HashMap<Character, Material> ingredients = new HashMap<>();
            for (String s2 : section.getConfigurationSection("ingredients").getKeys(false)) {
                ConfigurationSection ingredientSection = section.getConfigurationSection("ingredients." + s2);
                Material material = Material.matchMaterial(ingredientSection.getString("material"));
                char c = ingredientSection.getString("symbol").charAt(0);
                ingredients.put(c, material);
            }
            String[] pattern = section.getStringList("pattern").toArray(new String[0]);
            Material material = Material.matchMaterial(section.getString("result.material"));
            String displayName = section.getString("result.name").replace("&", "§");
            List<String> lore = section.getStringList("result.lore").stream().map(s -> s.replace("&", "§")).toList();
            Cure cure = new Cure(key, curedDiseases, ingredients, pattern, material, displayName, lore);
            this.cures.put(key, cure);
        }
        this.cures.values().forEach(Cure::load);
    }

    public List<String> getDisabledWorlds() {
        return this.disabledWorlds;
    }

    public Vector getContagiousArea() {
        return this.contagiousArea;
    }

    public Map<String, Disease> getAllDiseases() {
        if (this.allDisease == null) {
            this.allDisease = new HashMap<>();
        }
        return this.allDisease;
    }

    public Map<String, Disease> getContagiousDiseases() {
        if (this.contagiousDiseases == null) {
            this.contagiousDiseases = new HashMap<>();
            for (Disease value : this.getAllDiseases().values()) {
                if (!value.isContagious()) continue;
                this.contagiousDiseases.put(value.getId(), value);
            }
        }
        return this.contagiousDiseases;
    }

    public Map<String, Cure> getCures() {
        return this.cures;
    }
}

