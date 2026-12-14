package com.minecraftcitiesnetwork.health.disease;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TreatmentDamageAttribution {

    private static final TypedKey<Map<String, UUID>> KEY_APPLICATORS =
            new TypedKey<>(Keys.create("treatment-damage-applicators"));

    private TreatmentDamageAttribution() {
        throw new IllegalStateException("Cannot instantiate static utility class");
    }

    public static void setApplicator(
            @NotNull OnlinePlayer target,
            @NotNull Treatment treatment,
            @NotNull OnlinePlayer applicator
    ) {
        if (!treatment.data().sideEffectDamageFromApplicator() || target.equals(applicator)) {
            return;
        }
        Map<String, UUID> applicators = target.keyValueStore()
                .getOrCreate(KEY_APPLICATORS, HashMap::new);
        applicators.put(treatment.id(), applicator.getPlayer().getUniqueId());
    }

    public static void clearApplicator(@NotNull OnlinePlayer target, @NotNull String treatmentId) {
        target.keyValueStore().value(KEY_APPLICATORS).ifPresent(applicators -> applicators.remove(treatmentId));
    }

    public static void applyDamage(
            @NotNull OnlinePlayer victim,
            @NotNull SymptomHolder holder,
            double amount
    ) {
        Player player = victim.getPlayer();
        resolveDamageSource(victim, holder).ifPresentOrElse(
                source -> player.damage(amount, source),
                () -> player.damage(amount)
        );
    }

    public static boolean isInstantHarm(@NotNull PotionEffectType type) {
        return type.equals(PotionEffectType.INSTANT_DAMAGE);
    }

    /** As much as the vanilla effect deals. An amplifier of 0 is level I. */
    public static double instantHarmAmount(int amplifier) {
        return 6.0D * (1 << amplifier);
    }

    @NotNull
    private static Optional<Player> resolveDamageSource(
            @NotNull OnlinePlayer victim,
            @NotNull SymptomHolder holder
    ) {
        if (!(holder instanceof Treatment treatment) || !treatment.data().sideEffectDamageFromApplicator()) {
            return Optional.empty();
        }
        return victim.keyValueStore().value(KEY_APPLICATORS)
                .map(applicators -> applicators.get(treatment.id()))
                .map(Bukkit::getPlayer);
    }
}
