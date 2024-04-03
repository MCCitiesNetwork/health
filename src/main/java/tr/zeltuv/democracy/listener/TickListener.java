package tr.zeltuv.democracy.listener;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.UserManager;

import javax.annotation.Nonnull;
import java.util.Collection;

public class TickListener implements Listener {

    private final UserManager userManager;
    private final DiseaseManager diseaseManager;

    public TickListener(@Nonnull UserManager userManager, @Nonnull DiseaseManager diseaseManager) {
        this.userManager = userManager;
        this.diseaseManager = diseaseManager;
    }

    @EventHandler
    public void onServerTickEnd(@Nonnull ServerTickEndEvent event) {
        Collection< OnlinePlayer> users = this.userManager.getUsers().values();
        for (OnlinePlayer user : users) {
            user.checkAndApplyInfections(this.diseaseManager);
            for (Disease disease : this.diseaseManager.getAllDiseases().values()) {
                if (!user.isInfected(disease) && disease.canInfect(user)) {
                    disease.infect(user);
                }
            }
        }
    }

}
