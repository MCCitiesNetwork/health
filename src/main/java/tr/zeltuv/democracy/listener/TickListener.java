package tr.zeltuv.democracy.listener;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Collection;

public class TickListener implements Listener {

    private final PlayerManager playerManager;
    private final GameModelRegistry<Disease> diseaseRegistry;

    public TickListener(@Nonnull PlayerManager playerManager, @Nonnull GameModelRegistry<Disease> diseaseRegistry) {
        this.playerManager = playerManager;
        this.diseaseRegistry = diseaseRegistry;
    }

    @EventHandler
    public void onServerTickEnd(@Nonnull ServerTickEndEvent event) {
        Collection< OnlinePlayer> users = this.playerManager.onlinePlayers();
        for (OnlinePlayer user : users) {
            user.checkAndApplyDiseases();
            for (Disease disease : this.diseaseRegistry.values()) {
                if (!user.isInfected(disease) && disease.canInfect(user)) {
                    user.addDisease(disease);
                }
            }
        }
    }

}
