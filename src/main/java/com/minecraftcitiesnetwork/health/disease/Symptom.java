package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.TaskContainer;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Objects;

public class Symptom implements Identifiable {

    private final SymptomModelData data;

    public Symptom(@Nonnull SymptomModelData symptomModelData) {
        this.data = symptomModelData;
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
    public SymptomModelData data() {
        return this.data;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Symptom that)) {
            return false;
        }
        return this.id().equals(that.id());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id());
    }

    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer,
                             @Nonnull SymptomHolder holder,
                             @Nonnull EffectSource source) {
        Player player = onlinePlayer.getPlayer();
        if (source.announces()) {
            player.sendMessage(this.data.symptomMessage());
        }
        TaskContainer taskContainer = onlinePlayer.getTaskContainer(this);
        for (Action action : this.data.actions()) {
            if (action.getInterval() == -1) {
                if (!player.hasPermission(Permissions.BYPASS_PERMISSION)) {
                    action.apply(onlinePlayer, holder);
                }
            } else {
                taskContainer.scheduleRepeatingTask(() -> {
                    if (onlinePlayer.isAfk()) {
                        return;
                    }
                    if (!player.hasPermission(Permissions.BYPASS_PERMISSION)) {
                        action.apply(onlinePlayer, holder);
                    }
                }, action.getInterval());
            }
        }
        for (SoundData sound : this.data.sounds()) {
            int interval = sound.intervalTicks();
            taskContainer.scheduleRepeatingTask(() -> {
                if (onlinePlayer.isAfk() || player.hasPermission(Permissions.BYPASS_PERMISSION)) {
                    return;
                }
                World world = player.getWorld();
                world.playSound(player.getLocation(),
                        sound.sound(),
                        sound.yaw(),
                        sound.pitch());
            }, interval);
        }
    }

    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        onlinePlayer.shutdownTasks(this);
        for (Action action : this.data.actions()) {
            action.remove(onlinePlayer);
        }
    }
}
