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
import tr.zeltuv.democracy.player.PlayerData;

public interface IDatabase {
    boolean init(DiseasePlugin var1);

    void stop();

    void create(PlayerData var1);

    PlayerData get(UUID var1);

    void save(PlayerData var1);

    boolean exists(UUID var1);

    void removePlayer(Player var1);
}

