/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerPreLoginEvent
 *  org.bukkit.event.player.AsyncPlayerPreLoginEvent$Result
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package tr.zeltuv.democracy;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.cache.PlayerData;
import tr.zeltuv.democracy.database.IDatabase;
import tr.zeltuv.democracy.database.impl.MySQLDatabase;
import tr.zeltuv.democracy.disease.infection.DamageInfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;
import tr.zeltuv.democracy.disease.model.PillTreatmentData;
import tr.zeltuv.democracy.listener.PlayerListener;
import tr.zeltuv.democracy.listener.TickListener;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.manager.impl.CommandManager;
import tr.zeltuv.democracy.manager.impl.ConfigurationManager;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlaceholderManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.utils.DamageCache;
import tr.zeltuv.democracy.utils.Threads;
import tr.zeltuv.democracy.utils.model.Serializers;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Logger;

public class DiseasePlugin extends JavaPlugin {
    private static DiseasePlugin instance;
    private static Logger logger;
    public ConfigurationManager configurationManager = new ConfigurationManager();
    public UserManager userManager = new UserManager();
    public CommandManager commandManager = new CommandManager();
    public DiseaseManager diseaseManager = new DiseaseManager();
    public PlaceholderManager placeholderManager = new PlaceholderManager();
    private IDatabase database;
    private final IManager[] managers = new IManager[]{
            this.configurationManager,
            this.userManager,
            this.diseaseManager,
            this.commandManager,
            this.placeholderManager};

    @Override
    public void onEnable() {
        instance = this;
        Threads.init();
        for (IManager manager : this.managers) {
            manager.load(this);
        }
        loadDummyData();
        saveDummyData();
        this.database = new MySQLDatabase();
        // this.database.init(this);
        new PlayerListener(this);
        for (Player onlinePlayer : getServer().getOnlinePlayers()) {
            initPlayer(onlinePlayer);
        }
        TickListener tickListener = new TickListener(this.userManager, this.diseaseManager);
        getServer().getPluginManager().registerEvents(tickListener, this);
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
            DiseaseData diseaseData = node.get(DiseaseData.class);
        } catch (IOException ex) {
            getLogger().warning("Failed to load dummy data");
            ex.printStackTrace();
        }
    }

    private void saveDummyData() {
        DiseaseData diseaseData = DummyData.generateDiseaseData();
        PillTreatmentData pillTreatmentData = DummyData.generatePillTreatmentData();
        File file = new File(getDataFolder(), "dummy-data.yml");
        try {
            var loader = YamlConfigurationLoader.builder().file(file)
                    .defaultOptions(options -> options.serializers(Serializers.createDefaults()))
                    .indent(2)
                    .nodeStyle(NodeStyle.BLOCK)
                    .build();

            ConfigurationNode node = loader.createNode();
            node.node("dummy-disease").set(diseaseData);
            node.node("dummy-pill-treatment").set(pillTreatmentData);
            loader.save(node);
        } catch (IOException ex) {
            getLogger().warning("Failed to write dummy data!");
            ex.printStackTrace();
        }
    }

    public void initPlayer(Player player) {
        if (!this.database.exists(player.getUniqueId())) {
            this.userManager.getUsers().put(player, new OnlinePlayer(player, new PlayerData(player.getUniqueId(),
                    new ArrayList<>())));
            this.database.create(new PlayerData(player.getUniqueId(), new ArrayList<>()));
            return;
        }
        PlayerData playerData = this.database.get(player.getUniqueId());
        OnlinePlayer onlinePlayer = new OnlinePlayer(player, playerData);
        KeyValueStore keyValueStore = onlinePlayer.keyValueStore();
        // Initialize damage cache on join
        keyValueStore.value(DamageInfectionCriteria.KEY_DAMAGE_CACHE, new DamageCache());
        this.userManager.getUsers().put(player, onlinePlayer);
    }

    public IDatabase getDatabase() {
        return this.database;
    }

    @Override
    public void onDisable() {
        for (IManager manager : this.managers) {
            manager.unload();
        }
    }

    public static void log(String msg) {
        if (logger == null) {
            logger = DiseasePlugin.get().getLogger();
        }
        logger.info(msg);
    }

    public static DiseasePlugin get() {
        return instance;
    }
}

