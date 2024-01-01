/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package tr.zeltuv.democracy.disease.action.impl;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.disease.action.ActionType;

public class PotionEffectAction
extends Action {
    private PotionEffectType potionEffectType;
    private int duration;
    private int amplifier;
    private boolean particles;
    private PotionEffect potionEffect;

    public PotionEffectAction(int interval, PotionEffectType potionEffectType, int duration, int amplifier, boolean particles) {
        super(ActionType.POTION_EFFECT, interval);
        this.potionEffectType = potionEffectType;
        this.duration = duration;
        this.amplifier = amplifier;
        this.particles = particles;
        this.potionEffect = new PotionEffect(potionEffectType, duration * 20, amplifier - 1, true, particles);
    }

    @Override
    public void apply(Player player) {
        this.potionEffect.apply((LivingEntity)player);
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(this.potionEffectType);
    }

    public PotionEffect getPotionEffect() {
        return this.potionEffect;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    public int getDuration() {
        return this.duration;
    }

    public PotionEffectType getPotionEffectType() {
        return this.potionEffectType;
    }

    public boolean hasParticles() {
        return this.particles;
    }
}

