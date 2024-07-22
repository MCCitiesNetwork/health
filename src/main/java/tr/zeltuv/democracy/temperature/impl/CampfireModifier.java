/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.data.type.Campfire
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;

public class CampfireModifier extends TempModifier {

    private final double temp = Configuration.CONFIGURATION.getDouble("campfire-modifier.temp");
    private final double distance = Configuration.CONFIGURATION.getDouble("campfire-modifier.distance");

    public CampfireModifier() {
        super("campfire");
    }

    @Override
    public double getValue(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        boolean nearCampfire = Utils.findBlockNearby(CampfireModifier::isCampfire, player.getLocation(), (int) this.distance);
        return nearCampfire ? this.temp : 0.0;
    }

    private static boolean isCampfire(@Nonnull Block block) {
        if (block.getType() != Material.CAMPFIRE) {
            return false;
        }
        return ((Campfire) block.getBlockData()).isLit();
    }
}

