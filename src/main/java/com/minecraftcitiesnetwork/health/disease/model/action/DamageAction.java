/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.minecraftcitiesnetwork.health.disease.model.action;

import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.disease.TreatmentDamageAttribution;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;


public class DamageAction extends Action {
    private final double amount;

    public DamageAction(int interval, double amount) {
        super(ActionType.DAMAGE, interval);
        this.amount = amount;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        TreatmentDamageAttribution.applyDamage(onlinePlayer, holder, this.amount);
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
    }

    public double getDamageAmount() {
        return this.amount;
    }
}

