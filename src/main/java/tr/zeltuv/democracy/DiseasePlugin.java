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

import java.util.ArrayList;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.cache.PlayerData;
import tr.zeltuv.democracy.database.IDatabase;
import tr.zeltuv.democracy.database.impl.MySQLDatabase;
import tr.zeltuv.democracy.listener.PlayerListener;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.manager.impl.CommandManager;
import tr.zeltuv.democracy.manager.impl.ConfigurationManager;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlaceholderManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.utils.Threads;

public class DiseasePlugin
extends JavaPlugin {
    private static DiseasePlugin instance;
    private static Logger logger;
    public ConfigurationManager configurationManager = new ConfigurationManager();
    public UserManager userManager = new UserManager();
    public CommandManager commandManager = new CommandManager();
    public DiseaseManager diseaseManager = new DiseaseManager();
    public PlaceholderManager placeholderManager = new PlaceholderManager();
    private IDatabase database;
    private boolean isJoinable = false;
    private final IManager[] managers = new IManager[]{
            this.configurationManager,
            this.userManager,
            this.diseaseManager,
            this.commandManager,
            this.placeholderManager};

    public void onEnable() {
        instance = this;
        this.getServer().getPluginManager().registerEvents(new Listener(){

            @EventHandler
            public void onPreLogin(AsyncPlayerPreLoginEvent event) {
                if (!DiseasePlugin.this.isJoinable) {
                    event.setKickMessage(ChatColor.RED + "Server not initialized yet.");
                    event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
                }
            }
        }, this);
        Threads.init();
        for (IManager manager : this.managers) {
            manager.load(this);
        }
        this.database = new MySQLDatabase();
        this.database.init(this);
        new PlayerListener(this);
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            this.initPlayer(onlinePlayer);
        }
        this.isJoinable = true;
    }

    public void initPlayer(Player player) {
        if (!this.database.exists(player.getUniqueId())) {
            this.userManager.getUsers().put(player, new OnlinePlayer(player, new PlayerData(player.getUniqueId(), new ArrayList<String>())));
            this.database.create(new PlayerData(player.getUniqueId(), new ArrayList<String>()));
            return;
        }
        PlayerData playerData = this.database.get(player.getUniqueId());
        this.userManager.getUsers().put(player, new OnlinePlayer(player, playerData));
    }

    public IDatabase getDatabase() {
        return this.database;
    }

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

