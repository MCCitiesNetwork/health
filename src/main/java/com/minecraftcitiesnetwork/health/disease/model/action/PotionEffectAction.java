/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.minecraftcitiesnetwork.health.disease.model.action;

import io.papermc.paper.util.Tick;
import org.bukkit.potion.PotionEffect;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;

import javax.annotation.Nonnull;

public class PotionEffectAction extends Action {
    private final PotionData data;
    private final PotionEffect potionEffect;

    public PotionEffectAction(int interval, @Nonnull PotionData data) {
        super(ActionType.POTION_EFFECT, interval);
        this.data = data;
        int durationTicks = Tick.tick().fromDuration(data.duration());
        if (durationTicks <= 0) {
            throw new IllegalArgumentException(
                    "Potion effect duration must be positive (got " + durationTicks + " ticks)");
        }
        this.potionEffect = new PotionEffect(
                data.potionEffectType(),
                durationTicks,
                data.amplifier() - 1,
                true,
                data.particles()
        );
    }

    public PotionData data() {
        return this.data;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer) {
        this.potionEffect.apply(onlinePlayer.getPlayer());
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayer().removePotionEffect(this.data.potionEffectType());
    }
}

