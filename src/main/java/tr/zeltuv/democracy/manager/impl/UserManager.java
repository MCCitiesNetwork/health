/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.manager.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.IManager;

public class UserManager
implements IManager {
    private Map<Player, OnlinePlayer> users = new ConcurrentHashMap<Player, OnlinePlayer>();
    private DiseasePlugin plugin;
    private double defaultTemp;

    @Override
    public void load(DiseasePlugin plugin) {
        this.plugin = plugin;
        this.loadConfig();
    }

    public void loadConfig() {
        this.defaultTemp = Configuration.CONFIGURATION.getDouble("default-temp");
    }

    @Override
    public void unload() {
    }

    public Map<Player, OnlinePlayer> getUsers() {
        return this.users;
    }

    public double getDefaultTemp() {
        return this.defaultTemp;
    }
}

