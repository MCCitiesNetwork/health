package tr.zeltuv.democracy.listener;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Collection;

public class TickListener implements Listener {

    private final UserManager userManager;
    private final GameModelRegistry<Disease> diseaseRegistry;

    public TickListener(@Nonnull UserManager userManager, @Nonnull GameModelRegistry<Disease> diseaseRegistry) {
        this.userManager = userManager;
        this.diseaseRegistry = diseaseRegistry;
    }

    @EventHandler
    public void onServerTickEnd(@Nonnull ServerTickEndEvent event) {
        Collection< OnlinePlayer> users = this.userManager.onlinePlayers();
        for (OnlinePlayer user : users) {
            user.checkAndApplyInfections();
            for (Disease disease : this.diseaseRegistry.values()) {
                if (!user.isInfected(disease) && disease.canInfect(user)) {
                    disease.infect(user);
                }
            }
        }
    }

}
