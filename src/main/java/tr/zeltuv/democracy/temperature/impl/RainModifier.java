package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

import javax.annotation.Nonnull;

public class RainModifier extends TempModifier {
    private final double outHouse;

    public RainModifier(PluginConfiguration configuration) {
        super("rain");
        this.outHouse = configuration.root().temperature().environment().rain().outHouse();
    }

    @Override
    public double getValue(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        World world = player.getWorld();
        if (world.hasStorm()) {
            Block highestBlock = player.getLocation().getWorld().getHighestBlockAt(player.getLocation());
            if (highestBlock.getY() > player.getEyeLocation().getBlockY() && highestBlock.getY() < player.getEyeLocation().getBlockY() + 20) {
                return 0.0;
            }
            return this.outHouse;
        }
        return 0.0;
    }
}

