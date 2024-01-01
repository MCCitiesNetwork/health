/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.zaxxer.hikari.pool.HikariPool$PoolInitializationException
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.database.impl;

import com.zaxxer.hikari.pool.HikariPool;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.PlayerData;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.database.IDatabase;
import tr.zeltuv.democracy.database.mysql.objects.DataType;
import tr.zeltuv.democracy.database.mysql.objects.EzqlColumn;
import tr.zeltuv.democracy.database.mysql.objects.EzqlDatabase;
import tr.zeltuv.democracy.database.mysql.objects.EzqlRow;
import tr.zeltuv.democracy.database.mysql.objects.EzqlTable;
import tr.zeltuv.democracy.database.mysql.settings.EzqlCredentials;
import tr.zeltuv.democracy.utils.Threads;
import tr.zeltuv.democracy.utils.Utils;

public class MySQLDatabase
implements IDatabase {
    private DiseasePlugin plugin;
    private EzqlDatabase database;
    private EzqlTable table;

    @Override
    public boolean init(DiseasePlugin plugin) {
        this.plugin = plugin;
        this.database = new EzqlDatabase(new EzqlCredentials(Configuration.CONFIGURATION.getString("MySQL.host"), Configuration.CONFIGURATION.getString("MySQL.database"), Configuration.CONFIGURATION.getString("MySQL.user"), Configuration.CONFIGURATION.getString("MySQL.password"), Configuration.CONFIGURATION.getInt("MySQL.max-pool"), Configuration.CONFIGURATION.getInt("MySQL.port"), Configuration.CONFIGURATION.getBoolean("MySQL.use-ssl")));
        try {
            this.database.connect();
            this.table = this.database.addTable("player_data", EzqlColumn.get(DataType.VARCHAR, "uuid", 36, true), EzqlColumn.get(DataType.VARCHAR, "diseases", 1200));
            return true;
        }
        catch (HikariPool.PoolInitializationException exception) {
            DiseasePlugin.log("------------------------------------------------");
            DiseasePlugin.log("                     ERROR                      ");
            DiseasePlugin.log("Please connect your database to use the plugin !");
            DiseasePlugin.log("               (configuration.yml)              ");
            DiseasePlugin.log("------------------------------------------------");
            return false;
        }
    }

    @Override
    public void create(PlayerData playerData) {
        Threads.executeData(() -> {
            String uuid = playerData.getUuid().toString();
            String diseases = Utils.diseasesToString(playerData.getDiseases());
            this.table.pushRow(uuid, diseases);
        });
    }

    @Override
    public boolean exists(UUID uuid) {
        return Threads.getData(() -> {
            EzqlRow row = this.table.getSingleRow("uuid", uuid.toString());
            if (row.getValues().isEmpty()) {
                return false;
            }
            return true;
        });
    }

    @Override
    public PlayerData get(UUID uuid) {
        return Threads.getData(() -> {
            EzqlRow row = this.table.getSingleRow("uuid", uuid.toString());
            if (row.getValues().isEmpty()) {
                this.create(new PlayerData(uuid, new ArrayList<String>()));
                return new PlayerData(uuid, new ArrayList<String>());
            }
            List<String> diseases = Utils.fromStringToDisease((String)row.getValue("diseases"));
            return new PlayerData(uuid, diseases);
        });
    }

    @Override
    public void save(PlayerData playerData) {
        Threads.executeData(() -> {
            EzqlRow row = new EzqlRow("diseases", Utils.diseasesToString(playerData.getDiseases()));
            this.table.updateRow("uuid", playerData.getUuid().toString(), row);
        });
    }

    @Override
    public void stop() {
        this.database.disconnect();
    }

    @Override
    public void removePlayer(Player player) {
        Threads.executeData(() -> this.table.removeRows("uuid", player.getUniqueId().toString()));
    }
}

