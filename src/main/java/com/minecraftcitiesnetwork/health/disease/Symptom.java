package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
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
        if (source.announces()) {
            player.sendMessage(this.data.symptomMessage());
        }
        for (Action action : this.data.actions()) {
            if (action.getInterval() != -1) {
                repeat(onlinePlayer, action.getInterval(), () -> action.apply(onlinePlayer, holder));
            } else if (!player.hasPermission(Permissions.BYPASS_PERMISSION)) {
                action.apply(onlinePlayer, holder);
            }
        }
        for (SoundData sound : this.data.sounds()) {
            repeat(onlinePlayer, sound.intervalTicks(), () -> player.getWorld().playSound(player.getLocation(),
                    sound.sound(), sound.volume(), sound.pitch()));
        }
    }

    /** Repeats an effect, which pauses while the player is AFK or may bypass symptoms. */
    private void repeat(@NotNull OnlinePlayer onlinePlayer, int intervalTicks, @NotNull Runnable effect) {
        onlinePlayer.getTaskContainer(this).scheduleRepeatingTask(() -> {
            if (!onlinePlayer.isAfk() && !onlinePlayer.getPlayer().hasPermission(Permissions.BYPASS_PERMISSION)) {
                effect.run();
            }
        }, intervalTicks);
    }

    public void removeEffects(@NotNull OnlinePlayer onlinePlayer) {
        onlinePlayer.shutdownTasks(this);
        for (Action action : this.data.actions()) {
            action.remove(onlinePlayer);
        }
    }
}
