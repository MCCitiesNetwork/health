/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.zaxxer.hikari.HikariConfig
 */
package tr.zeltuv.democracy.database.mysql.settings;

import com.zaxxer.hikari.HikariConfig;
import tr.zeltuv.democracy.database.mysql.settings.CustomHikariSettings;
import tr.zeltuv.democracy.database.mysql.settings.EzqlCredentials;

public class DefaultHikariSettings
implements CustomHikariSettings {
    @Override
    public HikariConfig getHikariConfig(EzqlCredentials creds) {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:mysql://" + creds.getHost() + ":" + creds.getPort() + "/" + creds.getDatabase() + "?useSSL=" + creds.useSSL());
        hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
        hikariConfig.setUsername(creds.getUsername());
        hikariConfig.setPassword(creds.getPassword());
        hikariConfig.addDataSourceProperty("cachePrepStmts", (Object)"true");
        hikariConfig.addDataSourceProperty("prepStmtCacheSize", (Object)"250");
        hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", (Object)"2048");
        hikariConfig.setMinimumIdle(1);
        hikariConfig.setAutoCommit(true);
        hikariConfig.setMaximumPoolSize(creds.getMaxPool());
        return hikariConfig;
    }
}

