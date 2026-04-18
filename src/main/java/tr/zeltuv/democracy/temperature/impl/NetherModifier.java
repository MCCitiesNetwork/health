package tr.zeltuv.democracy.temperature.impl;

import org.bukkit.World;
import org.bukkit.entity.Player;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.temperature.TempModifier;

public class NetherModifier extends TempModifier {

    private final double nether;

    public NetherModifier(PluginConfiguration configuration) {
        super("nether");
        this.nether = configuration.getDouble("temperature.nether");
    }

    @Override
    public double getValue(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        if (player.getWorld().getEnvironment() == World.Environment.NETHER) {
            return this.nether;
        }
        return 0.0;
    }
}

