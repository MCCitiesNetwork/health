package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.model.SymptomData;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.TaskContainer;
import tr.zeltuv.democracy.utils.model.SoundData;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;

public class Symptom implements Identifiable {

    private final SymptomData data;

    public Symptom(@Nonnull SymptomData symptomData) {
        this.data = symptomData;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @Nonnull
    public Component name() {
        return this.data.name();
    }

    @Nonnull
    public SymptomData data() {
        return this.data;
    }

    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        player.sendMessage(this.data.symptomMessage());
        TaskContainer taskContainer = onlinePlayer.getTaskContainer(this);
        for (Action action : this.data.actions()) {
            taskContainer.scheduleTask(() -> action.apply(player), action.getInterval());
        }
        for (SoundData sound : this.data.sounds()) {
            int interval = sound.intervalTicks();
            World world = player.getWorld();
            taskContainer.scheduleTask(() -> world.playSound(player.getLocation(),
                    sound.sound(),
                    sound.yaw(),
                    sound.pitch()), interval);
        }
    }

    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        onlinePlayer.shutdownTasks(this);
        for (Action action : this.data.actions()) {
            action.remove(player);
        }
    }
}
