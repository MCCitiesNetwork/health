package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.TaskContainer;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;


public class Symptom implements Identifiable {

    private final SymptomModelData data;

    public Symptom(@NotNull SymptomModelData symptomModelData) {
        this.data = symptomModelData;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Component name() {
        return this.data.name();
    }

    @NotNull
    public SymptomModelData data() {
        return this.data;
    }

    public void applyEffects(@NotNull OnlinePlayer onlinePlayer,
                             @NotNull SymptomHolder holder,
                             @NotNull EffectSource source) {
        Player player = onlinePlayer.getPlayer();
        TaskContainer tasks = onlinePlayer.startSymptom(new SymptomCause(holder, this));
        if (source.announces()) {
            player.sendMessage(this.data.symptomMessage());
        }
        for (Action action : this.data.actions()) {
            if (action.getInterval() != -1) {
                repeat(onlinePlayer, tasks, action.getInterval(), () -> action.apply(onlinePlayer, holder));
            } else if (!player.hasPermission(Permissions.BYPASS_PERMISSION)) {
                action.apply(onlinePlayer, holder);
            }
        }
        for (SoundData sound : this.data.sounds()) {
            repeat(onlinePlayer, tasks, sound.intervalTicks(), () -> player.getWorld().playSound(player.getLocation(),
                    sound.sound(), sound.volume(), sound.pitch()));
        }
    }

    /** Repeats an effect, which pauses while the player is AFK or may bypass symptoms. */
    private static void repeat(@NotNull OnlinePlayer onlinePlayer, @NotNull TaskContainer tasks, int intervalTicks,
                               @NotNull Runnable effect) {
        tasks.scheduleRepeatingTask(() -> {
            if (!onlinePlayer.isAfk() && !onlinePlayer.getPlayer().hasPermission(Permissions.BYPASS_PERMISSION)) {
                effect.run();
            }
        }, intervalTicks);
    }

    /** Stops the effects {@code holder} causes. What another cause still keeps up stays. */
    public void removeEffects(@NotNull OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        if (onlinePlayer.endSymptom(new SymptomCause(holder, this))) {
            this.data.actions().forEach(action -> action.remove(onlinePlayer));
        }
    }

    /** Gives back lasting effects that dying removed. Repeating ones never stopped. */
    public void restoreAfterDeath(@NotNull OnlinePlayer onlinePlayer) {
        if (onlinePlayer.getPlayer().hasPermission(Permissions.BYPASS_PERMISSION)) {
            return;
        }
        this.data.actions().stream()
                .filter(action -> action.getInterval() == -1)
                .forEach(action -> action.restoreAfterDeath(onlinePlayer));
    }
}
