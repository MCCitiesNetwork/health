package com.minecraftcitiesnetwork.health.disease.model.action;

import io.papermc.paper.util.Tick;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentDamageAttribution;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;


public class PotionEffectAction extends Action {

    /** The server tick each potion action last gave its effect at, to give back only what is left after a death. */
    private static final TypedKey<Map<PotionEffectAction, Integer>> KEY_APPLIED_AT =
            new TypedKey<>(Keys.create("potion-applied-at"));

    private final PotionEffect potionEffect;

    public PotionEffectAction(int interval, @NotNull PotionData data) {
        super(interval);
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
                && TreatmentDamageAttribution.isInstantHarm(this.potionEffect.getType())) {
            double amount = TreatmentDamageAttribution.instantHarmAmount(this.potionEffect.getAmplifier());
            TreatmentDamageAttribution.applyDamage(onlinePlayer, holder, amount);
            return;
        }
        this.potionEffect.apply(player);
        onlinePlayer.keyValueStore().getOrCreate(KEY_APPLIED_AT, HashMap::new)
                .put(this, player.getServer().getCurrentTick());
    }

    /** Gives back the time the effect had left when the player died, and nothing if it had run out. */
    @Override
    public void restoreAfterDeath(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        Integer appliedAt = onlinePlayer.keyValueStore().getOrCreate(KEY_APPLIED_AT, HashMap::new).get(this);
        if (this.potionEffect.getType().isInstant() || appliedAt == null) {
            return;
        }
        int remaining = this.potionEffect.getDuration() - (player.getServer().getCurrentTick() - appliedAt);
        if (remaining > 0) {
            this.potionEffect.withDuration(remaining).apply(player);
        }
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        onlinePlayer.getPlayer().removePotionEffect(this.potionEffect.getType());
    }
}
