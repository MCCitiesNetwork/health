/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.database;

import java.util.UUID;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.PlayerData;

public interface IDatabase {
    public boolean init(DiseasePlugin var1);

    public void stop();

    public void create(PlayerData var1);

    public PlayerData get(UUID var1);

    public void save(PlayerData var1);

    public boolean exists(UUID var1);

    public void removePlayer(Player var1);
}

