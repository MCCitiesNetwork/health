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
        super(interval);
        this.data = data;
        this.potionEffect = new PotionEffect(
                data.potionEffectType(),
                Tick.tick().fromDuration(data.duration()),
                data.amplifier() - 1,
                true,
                data.particles()
        );
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        Player player = onlinePlayer.getPlayer();
        if (holder instanceof Treatment treatment
                && treatment.data().sideEffectDamageFromApplicator()
                && TreatmentDamageAttribution.isInstantHarm(this.data.potionEffectType())) {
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
