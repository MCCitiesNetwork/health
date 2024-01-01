/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.database.mysql.settings;

public class EzqlCredentials {
    private String host;
    private String database;
    private String username;
    private String password;
    private int maxPool;
    private int port;
    private boolean useSSL;

    public EzqlCredentials(String host, String database, String username, String password, int maxPool, int port, boolean useSSL) {
        this.host = host;
        this.database = database;
        this.username = username;
        this.password = password;
        this.maxPool = maxPool;
        this.port = port;
        this.useSSL = useSSL;
    }

    public String getHost() {
        return this.host;
    }

    public String getDatabase() {
        return this.database;
    }

    public String getUsername() {
        return this.username;
    }

    public String getPassword() {
        return this.password;
    }

    public int getMaxPool() {
        return this.maxPool;
    }

    public int getPort() {
        return this.port;
    }

    public boolean useSSL() {
        return this.useSSL;
    }
}

