/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.zaxxer.hikari.HikariConfig
 *  com.zaxxer.hikari.HikariDataSource
 */
package tr.zeltuv.democracy.database.mysql.objects;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import tr.zeltuv.democracy.database.mysql.objects.EzqlColumn;
import tr.zeltuv.democracy.database.mysql.objects.EzqlQuery;
import tr.zeltuv.democracy.database.mysql.objects.EzqlTable;
import tr.zeltuv.democracy.database.mysql.settings.CustomHikariSettings;
import tr.zeltuv.democracy.database.mysql.settings.DefaultHikariSettings;
import tr.zeltuv.democracy.database.mysql.settings.EzqlCredentials;

public class EzqlDatabase {
    private EzqlCredentials credentials;
    private EzqlQuery ezqlQuery = new EzqlQuery(this);
    private CustomHikariSettings customHikariSettings;
    private HikariDataSource hikariDataSource;
    private Map<String, EzqlTable> tables = new HashMap<String, EzqlTable>();

    public EzqlDatabase(EzqlCredentials credentials) {
        this.credentials = credentials;
        this.customHikariSettings = new DefaultHikariSettings();
    }

    public EzqlDatabase(EzqlCredentials credentials, CustomHikariSettings customHikariSettings) {
        this.credentials = credentials;
        this.customHikariSettings = customHikariSettings;
    }

    public Connection getConnection() throws SQLException {
        try {
            if (this.hikariDataSource == null) {
                this.connect();
            }
            return this.hikariDataSource.getConnection();
        }
        catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void connect() {
        HikariConfig hikariConfig = this.customHikariSettings.getHikariConfig(this.credentials);
        this.hikariDataSource = new HikariDataSource(hikariConfig);
    }

    public void disconnect() {
        this.hikariDataSource.close();
    }

    public EzqlTable getTable(String name) {
        return this.tables.get(name);
    }

    public EzqlTable addTable(String name, EzqlColumn ... ezqlColumns) {
        EzqlTable ezqlTable = new EzqlTable(name, this, ezqlColumns);
        this.tables.put(name, ezqlTable);
        this.ezqlQuery.createTable(ezqlTable);
        return ezqlTable;
    }

    protected EzqlQuery getEzqlQuery() {
        return this.ezqlQuery;
    }
}

