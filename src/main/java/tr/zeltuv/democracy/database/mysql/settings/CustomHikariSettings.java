/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.zaxxer.hikari.HikariConfig
 */
package tr.zeltuv.democracy.database.mysql.settings;

import com.zaxxer.hikari.HikariConfig;
import tr.zeltuv.democracy.database.mysql.settings.EzqlCredentials;

public interface CustomHikariSettings {
    public HikariConfig getHikariConfig(EzqlCredentials var1);
}

