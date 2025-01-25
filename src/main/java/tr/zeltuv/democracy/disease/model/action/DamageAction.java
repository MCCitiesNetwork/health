/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package tr.zeltuv.democracy.disease.model.action;

import org.bukkit.entity.Player;

public class DamageAction extends Action {
    private final double amount;

    public DamageAction(int interval, double amount) {
        super(ActionType.DAMAGE, interval);
        this.amount = amount;
    }

    @Override
    public void apply(Player player) {
        player.damage(this.amount);
    }

    @Override
    public void remove(Player player) {
    }

    public double getDamageAmount() {
        return this.amount;
    }
}

