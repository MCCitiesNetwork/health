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

import java.util.*;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.disease.action.ActionType;
import tr.zeltuv.democracy.disease.action.impl.CommandAction;
import tr.zeltuv.democracy.disease.action.impl.DamageAction;
import tr.zeltuv.democracy.disease.action.impl.PotionEffectAction;
import tr.zeltuv.democracy.disease.craft.Cure;
import tr.zeltuv.democracy.disease.infection.BiomeInfection;
import tr.zeltuv.democracy.disease.infection.ConsumeInfection;
import tr.zeltuv.democracy.disease.infection.DamageInfection;
import tr.zeltuv.democracy.disease.infection.MobDamageInfection;
import tr.zeltuv.democracy.disease.infection.ProximityInfection;
import tr.zeltuv.democracy.disease.infection.TemperatureInfection;
import tr.zeltuv.democracy.listener.ConsumeListener;
import tr.zeltuv.democracy.listener.DamageListener;
import tr.zeltuv.democracy.listener.HoldListener;
import tr.zeltuv.democracy.listener.InteractListener;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.utils.SoundWrapper;

public class DiseaseManager
implements IManager {
    private DiseasePlugin plugin;
    private Map<String, Disease> allDisease = null;
    private Map<String, Disease> contagiousDiseases = null;
    private Map<String, TemperatureInfection> temperatureDiseases = new HashMap<String, TemperatureInfection>();
    private Map<String, DamageInfection> damageDiseases = new HashMap<String, DamageInfection>();
    private Map<String, MobDamageInfection> mobDamageDiseases = new HashMap<String, MobDamageInfection>();
    private Map<String, ConsumeInfection> consumeDiseases = new HashMap<String, ConsumeInfection>();
    private Map<String, BiomeInfection> biomeDiseases = new HashMap<String, BiomeInfection>();
    private Map<String, ProximityInfection> proximityDiseases = new HashMap<String, ProximityInfection>();
    private Map<String, List<String>> disabledRegions = new HashMap<String, List<String>>();
    private Map<String, Cure> cures = new HashMap<String, Cure>();
    private List<String> disabledWorlds = new ArrayList<String>();
    private Vector contagiousArea = null;

    @Override
    public void load(DiseasePlugin plugin) {
        this.plugin = plugin;
        this.loadDiseases();
        this.loadCures();
        this.loadContagiousArea();
        this.loadDisableWorlds();
        this.loadDisableRegions();
        Bukkit.getPluginManager().registerEvents((Listener)new ConsumeListener(plugin, this), (Plugin)plugin);
        Bukkit.getPluginManager().registerEvents((Listener)new DamageListener(plugin, this), (Plugin)plugin);
        Bukkit.getPluginManager().registerEvents((Listener)new HoldListener(plugin, this), (Plugin)plugin);
        Bukkit.getPluginManager().registerEvents((Listener)new InteractListener(plugin, this), (Plugin)plugin);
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
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt((Location)location));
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

    public void loadDiseases() {
        FileConfiguration configuration = Configuration.DISEASES.getFileConfiguration();
        for (String key : configuration.getKeys(false)) {
            ConfigurationSection section = configuration.getConfigurationSection(key);
            String displayName = section.getString("display-name").replace("&", "§");
            double infectionChance = section.getDouble("infection-chance");
            String description = section.getString("description").replace("&", "§");
            String symptomsMessage = section.getString("symptoms-message").replace("&", "§");
            InfectionType infectionType = InfectionType.valueOf(section.getString("infection-type").toUpperCase());
            String infectionMethod = section.getString("infection-method");
            boolean contagious = section.getBoolean("contagious");
            double contagiousChance = section.getDouble("contagious-chance");
            String infectionMessage = section.getString("infection-message").replace("&", "§");
            String cureMessage = section.getString("cure-message").replace("&", "§");
            HashMap<SoundWrapper, Integer> sounds = new HashMap<>();
            for (String s22 : section.getStringList("sounds")) {
                String[] strings = (s22).split(":");
                int i = Integer.parseInt(strings[0]);
                SoundWrapper soundWrapper = new SoundWrapper((s22).replaceFirst(strings[0] + ":", ""));
                sounds.put(soundWrapper, i);
            }
            ArrayList<Action> actionList = new ArrayList<Action>();
            for (String actions : section.getConfigurationSection("actions").getKeys(false)) {
                ConfigurationSection actionSection = section.getConfigurationSection("actions." + actions);
                ActionType actionType = ActionType.valueOf(actionSection.getString("type"));
                int interval = actionSection.getInt("interval");
                switch (actionType) {
                    case DAMAGE: {
                        double amount = actionSection.getDouble("amount");
                        actionList.add(new DamageAction(interval, amount));
                        break;
                    }
                    case COMMAND: {
                        List<String> commands = actionSection.getStringList("commands");
                        actionList.add(new CommandAction(interval, commands));
                        break;
                    }
                    case POTION_EFFECT: {
                        int duration = actionSection.getInt("duration");
                        int amplifier = actionSection.getInt("amplifier");
                        boolean particles = actionSection.getBoolean("particles");
                        PotionEffectType potionEffectType = PotionEffectType.getByName(actionSection.getString("potion"));
                        actionList.add(new PotionEffectAction(interval, potionEffectType, duration, amplifier, particles));
                    }
                }
            }
            switch (infectionType) {
                case DAMAGE: {
                    List<String> infectionMethods = section.getStringList("infection-method");
                    HashMap<EntityDamageEvent.DamageCause, Double> damages = new HashMap<EntityDamageEvent.DamageCause, Double>();
                    for (String method : infectionMethods) {
                        String[] strings = method.split(":");
                        EntityDamageEvent.DamageCause damageCause = EntityDamageEvent.DamageCause.valueOf(strings[0].toUpperCase());
                        double min = Double.parseDouble(strings[1]);
                        damages.put(damageCause, min);
                    }
                    this.damageDiseases.put(key, new DamageInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, damages));
                    break;
                }
                case PROXIMITY: {
                    List<String> infectionMethods = section.getStringList("infection-method");
                    HashMap<EntityType, Integer> entityTypes = new HashMap<EntityType, Integer>();
                    for (String method : infectionMethods) {
                        String[] strings = method.split(":");
                        EntityType entityType = EntityType.valueOf((String)strings[0].toUpperCase());
                        int distance = Integer.parseInt(strings[1]);
                        entityTypes.put(entityType, distance);
                    }
                    this.proximityDiseases.put(key, new ProximityInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, entityTypes));
                    break;
                }
                case MOBDAMAGE: {
                    EntityType entityType = EntityType.valueOf((String)infectionMethod.split(":")[0].toUpperCase());
                    double damage = Double.parseDouble(infectionMethod.split(":")[1]);
                    this.mobDamageDiseases.put(key, new MobDamageInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, entityType, damage));
                    break;
                }
                case CONSUME: {
                    List<String> infectionMethods = section.getStringList("infection-method");
                    ArrayList<Material> materials = new ArrayList<Material>();
                    for (String method : infectionMethods) {
                        if (Material.matchMaterial((String)method) == null) {
                            System.out.println("ERROR IN CONFIG FOR " + displayName + ", '" + method + "' MATERIAL DOESN'T EXIST.");
                        }
                        materials.add(Material.matchMaterial((String)method));
                    }
                    this.consumeDiseases.put(key, new ConsumeInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, materials));
                    break;
                }
                case BIOME: {
                    List<Biome> biomes = section.getStringList("infection-method").stream().map(s -> Biome.valueOf((String)s.toUpperCase())).toList();
                    this.biomeDiseases.put(key, new BiomeInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, biomes));
                    break;
                }
                case TEMPERATURE: {
                    String[] strings = infectionMethod.split(":");
                    InfectionType.Operator operator = strings[0].equals(">") ? InfectionType.Operator.MORE : InfectionType.Operator.LESS;
                    int temp = Integer.parseInt(strings[1]);
                    this.temperatureDiseases.put(key, new TemperatureInfection(key, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sounds, actionList, operator, temp));
                }
            }
        }
    }

    public Map<String, ConsumeInfection> getConsumeDiseases() {
        return this.consumeDiseases;
    }

    public Map<String, DamageInfection> getDamageDiseases() {
        return this.damageDiseases;
    }

    public Map<String, TemperatureInfection> getTemperatureDiseases() {
        return this.temperatureDiseases;
    }

    public Map<String, ProximityInfection> getProximityDiseases() {
        return this.proximityDiseases;
    }

    public List<String> getDisabledWorlds() {
        return this.disabledWorlds;
    }

    public Vector getContagiousArea() {
        return this.contagiousArea;
    }

    public Map<String, Disease> getAllDiseases() {
        if (this.allDisease == null) {
            this.allDisease = new HashMap<String, Disease>();
            this.allDisease.putAll(this.consumeDiseases);
            this.allDisease.putAll(this.damageDiseases);
            this.allDisease.putAll(this.temperatureDiseases);
            this.allDisease.putAll(this.mobDamageDiseases);
            this.allDisease.putAll(this.proximityDiseases);
            this.allDisease.putAll(this.biomeDiseases);
        }
        return this.allDisease;
    }

    public Map<String, Disease> getContagiousDiseases() {
        if (this.contagiousDiseases == null) {
            this.contagiousDiseases = new HashMap<String, Disease>();
            for (Disease value : this.getAllDiseases().values()) {
                if (!value.isContagious()) continue;
                this.contagiousDiseases.put(value.getId(), value);
            }
        }
        return this.contagiousDiseases;
    }

    public Map<String, BiomeInfection> getBiomeDiseases() {
        return this.biomeDiseases;
    }

    public Map<String, MobDamageInfection> getMobDamageDiseases() {
        return this.mobDamageDiseases;
    }

    public Map<String, Cure> getCures() {
        return this.cures;
    }
}

