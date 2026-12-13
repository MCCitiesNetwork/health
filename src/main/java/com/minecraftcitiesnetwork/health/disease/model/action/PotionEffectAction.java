package com.minecraftcitiesnetwork.health.disease.model.action;

import io.papermc.paper.util.Tick;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentDamageAttribution;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;
import org.jetbrains.annotations.NotNull;


public class PotionEffectAction extends Action {
    private final PotionData data;
    private final PotionEffect potionEffect;

    public PotionEffectAction(int interval, @NotNull PotionData data) {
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
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        Player player = onlinePlayer.getPlayer();
        if (holder instanceof Treatment treatment
                && treatment.sideEffectDamageFromApplicator()
                && TreatmentDamageAttribution.isInstantHarm(this.data.potionEffectType())
                && TreatmentDamageAttribution.shouldApplyInstantHarmDirectly(player)) {
            double amount = TreatmentDamageAttribution.instantHarmAmount(this.potionEffect.getAmplifier());
            TreatmentDamageAttribution.applyDamage(onlinePlayer, holder, amount);
            return;
        }
        this.potionEffect.apply(player);
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayer().removePotionEffect(this.data.potionEffectType());
    }
}
