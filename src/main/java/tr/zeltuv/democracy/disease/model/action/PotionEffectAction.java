/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package tr.zeltuv.democracy.disease.model.action;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import tr.zeltuv.democracy.utils.PotionData;

import javax.annotation.Nonnull;

public class PotionEffectAction extends Action {
    private final PotionData data;
    private final PotionEffect potionEffect;

    public PotionEffectAction(int interval, @Nonnull PotionData data) {
        super(ActionType.POTION_EFFECT, interval);
        this.data = data;
        this.potionEffect = new PotionEffect(
                data.potionEffectType(),
                data.durationSeconds() * 20,
                data.amplifier() - 1,
                true,
                data.particles()
        );
    }

    public PotionData data() {
        return this.data;
    }

    @Override
    public void apply(Player player) {
        this.potionEffect.apply(player);
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(this.data.potionEffectType());
    }
}

