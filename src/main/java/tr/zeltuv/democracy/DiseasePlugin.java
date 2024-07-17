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

import org.bukkit.plugin.java.JavaPlugin;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import tr.zeltuv.democracy.database.BlockDatabaseAdapter;
import tr.zeltuv.democracy.database.PlayerDatabaseAdapter;
import tr.zeltuv.democracy.disease.model.DiseaseData;
import tr.zeltuv.democracy.disease.model.PillTreatmentData;
import tr.zeltuv.democracy.listener.PlayerListener;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.manager.impl.CommandManager;
import tr.zeltuv.democracy.manager.impl.ConfigurationManager;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlaceholderManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.PlayerFactory;
import tr.zeltuv.democracy.player.SimplePlayerFactory;
import tr.zeltuv.democracy.utils.ExecutorUtil;
import tr.zeltuv.democracy.utils.model.Serializers;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

public class DiseasePlugin extends JavaPlugin {
    private static DiseasePlugin instance;
    private static Logger logger;


    private DatabaseSettings databaseSettings;
    private BlockDatabaseAdapter blockDatabaseAdapter;
    private PlayerDatabaseAdapter playerDatabaseAdapter;
    private UserManager userManager;
    private ExecutorUtil executorUtil = new ExecutorUtil(this);
    private PlayerFactory playerFactory;

    private ConfigurationManager configurationManager = new ConfigurationManager();
    private CommandManager commandManager;
    private DiseaseManager diseaseManager;
    private PlaceholderManager placeholderManager;

    private IManager[] managers;

    @Override
    public void onLoad() {
        // FIXME load database settings
        this.blockDatabaseAdapter = new BlockDatabaseAdapter(this.databaseSettings);
        this.playerDatabaseAdapter = new PlayerDatabaseAdapter(this.databaseSettings);
    }

    private void loadManagers() {
        this.userManager = new UserManager(this, this.executorUtil, this.playerFactory, this.playerDatabaseAdapter);
        this.diseaseManager = new DiseaseManager(this.userManager);
        this.commandManager = new CommandManager(this, this.userManager, this.diseaseManager);
        this.placeholderManager = new PlaceholderManager(this.userManager);
        this.managers = new IManager[]{
                this.configurationManager,
                this.userManager,
                this.diseaseManager,
                this.commandManager,
                this.placeholderManager};
        for (IManager manager : this.managers) {
            manager.load(this);
        }
    }

    @Override
    public void onEnable() {
        instance = this;
        this.playerFactory = new SimplePlayerFactory(this, this.diseaseManager, this.userManager);
        loadManagers();
        loadDummyData();
        saveDummyData();
        new PlayerListener(this, this.userManager);
    }

    @Override
    public void onDisable() {
        for (IManager manager : this.managers) {
            manager.unload();
        }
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

    @Deprecated(forRemoval = true)
    public static void log(String msg) {
        if (logger == null) {
            logger = DiseasePlugin.get().getLogger();
        }
        logger.info(msg);
    }

    @Deprecated(forRemoval = true)
    public static DiseasePlugin get() {
        return instance;
    }
}

